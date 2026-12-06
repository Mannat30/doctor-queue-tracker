
import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
    Stethoscope,
    LogOut,
    RefreshCw,
    MapPin,
    Clock,
    Ticket,
    Users,
    CheckCircle2,
    CalendarDays,
    Activity
} from "lucide-react";

import api from "../api/axios";

const travelPresets = [15, 30, 45, 60, 90, 120];

export default function PatientDashboard() {
    const navigate = useNavigate();

    const [clinics, setClinics] = useState([]);
    const [selectedClinic, setSelectedClinic] = useState(null);
    const [token, setToken] = useState(null);

    const [loading, setLoading] = useState(true);
    const [booking, setBooking] = useState(false);
    const [refreshing, setRefreshing] = useState(false);

    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    const [travelTimeMinutes, setTravelTimeMinutes] = useState("");

    // Today's clinic schedule
    const getTodayDate = () => {
        const today = new Date();
        const offset = today.getTimezoneOffset();

        return new Date(today.getTime() - offset * 60000)
            .toISOString()
            .split("T")[0];
    };

    const [schedule, setSchedule] = useState(null);
    const [scheduleLoading, setScheduleLoading] = useState(false);
    const [scheduleError, setScheduleError] = useState("");

    const todayDate = getTodayDate();
    const [selectedBookingDate, setSelectedBookingDate] = useState(todayDate);

    const getMaxBookingDate = () => {
        const date = new Date();
        date.setDate(date.getDate() + 7);
        const offset = date.getTimezoneOffset();
        return new Date(date.getTime() - offset * 60000).toISOString().split("T")[0];
    };

    const formatTime = (time) =>
        time ? String(time).substring(0, 5) : "Not set";

    const formatClockTime = (date) =>
        date.toLocaleTimeString("en-IN", {
            hour: "2-digit",
            minute: "2-digit"
        });

    const email = localStorage.getItem("email") || "Patient";
    const firstName = email.split("@")[0];

    // Load all available clinics
    useEffect(() => {
        const loadClinics = async () => {
            try {
                const response = await api.get("/clinics");

                const clinicList = Array.isArray(response.data)
                    ? response.data
                    : [];

                setClinics(clinicList);

                if (clinicList.length > 0) {
                    setSelectedClinic(clinicList[0]);
                }
            } catch (err) {
                console.error("Clinic loading error:", err);

                setError(
                    err.response?.data?.message ||
                    "Unable to load clinics."
                );
            } finally {
                setLoading(false);
            }
        };

        loadClinics();
    }, []);

    // Load selected clinic's schedule for today
    useEffect(() => {
        if (!selectedClinic) return;

        let active = true;

        const loadSchedule = async () => {
            setScheduleLoading(true);
            setScheduleError("");
            setSchedule(null);

            try {
                const response = await api.get(
                    `/schedules/clinics/${selectedClinic.id}`,
                    { params: { date: selectedBookingDate } }
                );

                if (active) {
                    setSchedule(response.data);
                }
            } catch (err) {
                if (!active) return;

                if (err.response?.status === 404) {
                    setSchedule(null);
                    setScheduleError(
                        "Today's clinic schedule has not been published yet."
                    );
                } else {
                    setScheduleError(
                        err.response?.data?.message ||
                        "Unable to load clinic timings."
                    );
                }
            } finally {
                if (active) {
                    setScheduleLoading(false);
                }
            }
        };

        loadSchedule();

        return () => {
            active = false;
        };
    }, [selectedClinic, selectedBookingDate]);

    // Load patient's token status
    const fetchTokenStatus = useCallback(
        async (clinicId, showLoader = false) => {
            if (!clinicId) return;

            if (showLoader) {
                setRefreshing(true);
            }

            try {
                const response = await api.get(
                    `/tokens/clinics/${clinicId}/my-status`,
                    { params: { date: selectedBookingDate } }
                );

                setToken(response.data);
                setError("");

            } catch (err) {
                if (err.response?.status === 404) {
                    setToken(null);
                    setError("");
                } else {
                    console.error("Token status error:", err);

                    setError(
                        err.response?.data?.message ||
                        "Unable to load token status."
                    );
                }
            } finally {
                setRefreshing(false);
            }
        },
        [selectedBookingDate]
    );

    // Refresh token status every 5 seconds
    useEffect(() => {
        if (!selectedClinic) return;

        fetchTokenStatus(selectedClinic.id);

        const intervalId = setInterval(() => {
            fetchTokenStatus(selectedClinic.id);
        }, 5000);

        return () => clearInterval(intervalId);
    }, [selectedClinic, fetchTokenStatus]);

    // Book a token
    const handleBookToken = async () => {
        if (!selectedClinic || booking) return;

        const travelTime = Number(travelTimeMinutes);

        if (
            travelTimeMinutes === "" ||
            !Number.isInteger(travelTime) ||
            travelTime < 1 ||
            travelTime > 300
        ) {
            setError(
                "Please enter travel time between 1 and 300 minutes."
            );
            return;
        }

        if (schedule && !schedule.available) {
            setError("This clinic is unavailable on the selected date.");
            return;
        }

        setBooking(true);
        setError("");
        setNotice("");

        try {
            const response = await api.post(
                `/tokens/clinics/${selectedClinic.id}/book`,
                {
                    bookingDate: selectedBookingDate,
                    travelTimeMinutes: travelTime
                }
            );

            setToken(response.data);
            setNotice("Your token has been booked successfully!");

        } catch (err) {
            console.error(
                "Booking error:",
                err.response?.data || err
            );

            setError(
                err.response?.data?.message ||
                err.response?.data?.detail ||
                "Unable to book your token."
            );

            if (err.response?.status === 409) {
                await fetchTokenStatus(selectedClinic.id);
            }
        } finally {
            setBooking(false);
        }
    };

    // Logout
    const handleLogout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("role");
        localStorage.removeItem("email");

        navigate("/login");
    };

    const getStatusClass = (status) => {
        switch (status) {
            case "WAITING":
                return "status-waiting";
            case "CALLED":
                return "status-called";
            case "DONE":
                return "status-done";
            case "SKIPPED":
                return "status-skipped";
            default:
                return "";
        }
    };

    // Suggested departure calculation
    const getDepartureSuggestion = () => {
        if (!token) return null;

        const waitMinutes = Number(token.estimatedWaitMinutes);
        const travelMinutes = Number(
            token.travelTimeMinutes ?? travelTimeMinutes
        );

        if (
            !Number.isFinite(waitMinutes) ||
            waitMinutes < 0 ||
            !Number.isFinite(travelMinutes) ||
            travelMinutes <= 0
        ) {
            return null;
        }

        const departure = new Date(
            Date.now() + (waitMinutes - travelMinutes) * 60000
        );

        return {
            travelMinutes,
            departureTime: departure,
            leaveNow: departure <= new Date()
        };
    };

    return (
        <div className="patient-layout">

            {/* Sidebar */}
            <aside className="patient-sidebar">

                <div className="sidebar-brand">
                    <div className="brand-icon">
                        <Stethoscope size={23} />
                    </div>
                    <span>QueueCare</span>
                </div>

                <div className="sidebar-label">
                    PATIENT PORTAL
                </div>

                <div className="patient-sidebar-link active">
                    <Activity size={19} />
                    My dashboard
                </div>

                <div className="patient-sidebar-bottom">
                    <div className="patient-user">

                        <div className="avatar">
                            {firstName.charAt(0).toUpperCase()}
                        </div>

                        <div className="user-details">
                            <strong>{firstName}</strong>
                            <span>Patient</span>
                        </div>

                        <button
                            className="icon-button"
                            onClick={handleLogout}
                            title="Logout"
                        >
                            <LogOut size={18} />
                        </button>

                    </div>
                </div>

            </aside>

            {/* Main content */}
            <main className="patient-main">

                <header className="patient-topbar">

                    <div className="breadcrumb">
                        Patient portal <span>›</span>
                        <strong>Dashboard</strong>
                    </div>

                    <span className="today-label">
                        <CalendarDays size={17} />

                        {new Date().toLocaleDateString("en-IN", {
                            day: "numeric",
                            month: "short",
                            year: "numeric"
                        })}
                    </span>

                </header>

                <div className="patient-content">

                    {/* Welcome */}
                    <section className="patient-welcome">

                        <div>
                            <span className="section-eyebrow">
                                YOUR HEALTH, YOUR TIME
                            </span>

                            <h1>
                                Hello, {firstName} <span>✦</span>
                            </h1>

                            <p>
                                Book your clinic token and track your turn
                                without waiting in a long queue.
                            </p>
                        </div>

                        <div className="patient-welcome-icon">
                            <Stethoscope size={38} />
                        </div>

                    </section>

                    {error && (
                        <div className="dashboard-error">
                            {error}
                        </div>
                    )}

                    {notice && (
                        <div className="dashboard-notice">
                            {notice}
                        </div>
                    )}

                    {/* Clinic selection */}
                    <section className="patient-panel">

                        <div className="panel-heading">

                            <div>
                                <span className="section-eyebrow">
                                    FIND YOUR DOCTOR
                                </span>

                                <h2>Available clinics</h2>
                            </div>

                            <span className="queue-count">
                                {clinics.length} clinics
                            </span>

                        </div>

                        {loading ? (
                            <div className="empty-state">
                                <RefreshCw className="spin" size={22} />
                                <p>Loading clinics...</p>
                            </div>
                        ) : clinics.length === 0 ? (
                            <div className="empty-state">
                                <Stethoscope size={32} />
                                <h3>No clinics available</h3>
                                <p>Please check again later.</p>
                            </div>
                        ) : (
                            <div className="patient-clinic-grid">

                                {clinics.map((clinic) => (
                                    <article
                                        className={`patient-clinic-card ${
                                            selectedClinic?.id === clinic.id
                                                ? "selected"
                                                : ""
                                        }`}
                                        key={clinic.id}
                                    >

                                        <div className="clinic-card-top">

                                            <div className="clinic-symbol">
                                                <Stethoscope size={24} />
                                            </div>

                                            {selectedClinic?.id === clinic.id && (
                                                <CheckCircle2
                                                    size={21}
                                                    className="selected-check"
                                                />
                                            )}

                                        </div>

                                        <h3>{clinic.name}</h3>

                                        <p>{clinic.doctorName}</p>

                                        <div className="clinic-meta">
                                            <span>
                                                <Clock size={15} />
                                                {clinic.avgConsultTime} min per patient
                                            </span>
                                        </div>

                                        <button
                                            className="select-clinic-button"
                                            onClick={() => {
                                                setSelectedClinic(clinic);
                                                setToken(null);
                                                setError("");
                                                setNotice("");
                                                setTravelTimeMinutes("");
                                            }}
                                        >
                                            {selectedClinic?.id === clinic.id
                                                ? "Selected clinic"
                                                : "Select clinic"}
                                        </button>

                                    </article>
                                ))}

                            </div>
                        )}

                    </section>

                    {/* Selected clinic schedule */}
                    {selectedClinic && (
                        <section className="patient-panel clinic-schedule-panel">

                            <div className="panel-heading">

                                <div>
                                    <span className="section-eyebrow">
                                        TODAY'S CLINIC HOURS
                                    </span>

                                    <h2>Clinic schedule</h2>
                                </div>

                                <span className="queue-count">
                                    {todayDate}
                                </span>

                            </div>

                            {scheduleLoading ? (
                                <div className="empty-state">
                                    <RefreshCw
                                        className="spin"
                                        size={20}
                                    />
                                    <p>Loading clinic timings...</p>
                                </div>
                            ) : schedule ? (
                                <>
                                    <div className="clinic-schedule-grid">

                                        <div className="clinic-schedule-item">
                                            <Clock size={19} />
                                            <span>Opening</span>
                                            <strong>
                                                {formatTime(schedule.openingTime)}
                                            </strong>
                                        </div>

                                        <div className="clinic-schedule-item">
                                            <Clock size={19} />
                                            <span>Closing</span>
                                            <strong>
                                                {formatTime(schedule.closingTime)}
                                            </strong>
                                        </div>

                                        <div className="clinic-schedule-item">
                                            <Activity size={19} />
                                            <span>Consultation</span>
                                            <strong>
                                                {schedule.avgConsultTime} min/patient
                                            </strong>
                                        </div>

                                        <div className="clinic-schedule-item">
                                            <CalendarDays size={19} />
                                            <span>Break</span>
                                            <strong>
                                                {schedule.breakStartTime
                                                    ? `${formatTime(schedule.breakStartTime)} - ${formatTime(schedule.breakEndTime)}`
                                                    : "No break"}
                                            </strong>
                                        </div>

                                    </div>

                                    <div
                                        className={`clinic-availability ${
                                            schedule.available
                                                ? "available"
                                                : "unavailable"
                                        }`}
                                    >
                                        <span />

                                        {schedule.available
                                            ? "Clinic is available today"
                                            : "Clinic is unavailable today"}
                                    </div>
                                </>
                            ) : (
                                <div className="schedule-unavailable-message">
                                    {scheduleError ||
                                        "Clinic schedule is not available."}
                                </div>
                            )}

                        </section>
                    )}

                    {/* Booking and token status */}
                    {selectedClinic && (
                        <section className="patient-panel token-panel">

                            <div className="panel-heading">

                                <div>
                                    <span className="section-eyebrow">
                                        YOUR QUEUE
                                    </span>

                                    <h2>My token</h2>
                                </div>

                                <button
                                    className="secondary-button"
                                    onClick={() =>
                                        fetchTokenStatus(
                                            selectedClinic.id,
                                            true
                                        )
                                    }
                                    disabled={refreshing}
                                >
                                    <RefreshCw
                                        size={16}
                                        className={refreshing ? "spin" : ""}
                                    />
                                    Refresh
                                </button>

                            </div>

                            {!token ? (
                                <div className="booking-box">

                                    <div className="booking-icon">
                                        <Ticket size={34} />
                                    </div>

                                    <h3>Book your clinic token</h3>

                                    <p>
                                        You have not booked a token for this
                                        date. Select a date and book your place in the queue.
                                    </p>

                                    <div className="selected-clinic-name">
                                        <MapPin size={17} />
                                        {selectedClinic.name}
                                    </div>

                                    <div className="booking-date-selector">
                                        <label htmlFor="bookingDate">Appointment date</label>
                                        <input
                                            id="bookingDate"
                                            type="date"
                                            min={todayDate}
                                            max={getMaxBookingDate()}
                                            value={selectedBookingDate}
                                            onChange={(event) => {
                                                setSelectedBookingDate(event.target.value);
                                                setError("");
                                                setNotice("");
                                            }}
                                        />
                                        <small>You can book up to 7 days in advance.</small>
                                    </div>

                                    {/* Travel time selector */}
                                    <div className="travel-selector">

                                        <div className="travel-selector-heading">

                                            <div className="travel-clock-icon">
                                                <Clock size={20} />
                                            </div>

                                            <div>
                                                <h4>
                                                    How long will it take you
                                                    to reach the clinic?
                                                </h4>

                                                <p>
                                                    Select your estimated travel time
                                                </p>
                                            </div>

                                        </div>

                                        <div className="travel-options">

                                            {travelPresets.map((minutes) => (
                                                <button
                                                    key={minutes}
                                                    type="button"
                                                    className={`travel-option ${
                                                        Number(travelTimeMinutes) === minutes
                                                            ? "active"
                                                            : ""
                                                    }`}
                                                    onClick={() => {
                                                        setTravelTimeMinutes(
                                                            String(minutes)
                                                        );
                                                        setError("");
                                                    }}
                                                >
                                                    <Clock size={15} />

                                                    {minutes < 60
                                                        ? `${minutes} min`
                                                        : `${minutes / 60} hr${minutes > 60 ? "s" : ""}`}
                                                </button>
                                            ))}

                                        </div>

                                        <div className="custom-travel-time">

                                            <label htmlFor="travelTime">
                                                Or enter custom time
                                            </label>

                                            <div className="custom-input-wrapper">

                                                <input
                                                    id="travelTime"
                                                    type="number"
                                                    min="1"
                                                    max="300"
                                                    placeholder="Enter minutes"
                                                    value={travelTimeMinutes}
                                                    onChange={(e) => {
                                                        setTravelTimeMinutes(
                                                            e.target.value
                                                        );
                                                        setError("");
                                                    }}
                                                />

                                                <span>minutes</span>

                                            </div>

                                        </div>

                                        {travelTimeMinutes !== "" &&
                                            Number(travelTimeMinutes) >= 1 &&
                                            Number(travelTimeMinutes) <= 300 && (
                                                <div className="travel-selection-info">
                                                    <CheckCircle2 size={16} />

                                                    Estimated travel time:{" "}
                                                    <strong>
                                                        {travelTimeMinutes} minutes
                                                    </strong>
                                                </div>
                                            )}

                                    </div>

                                    <button
                                        className="book-token-button"
                                        onClick={handleBookToken}
                                        disabled={
                                            booking ||
                                            (schedule && !schedule.available)
                                        }
                                    >
                                        <Ticket size={18} />

                                        {booking
                                            ? "Booking your token..."
                                            : schedule && !schedule.available
                                                ? "Clinic unavailable today"
                                                : "Book my token"}
                                    </button>

                                </div>
                            ) : (
                                <div className="token-result">

                                    <div className="token-result-top">

                                        <div>
                                            <span className="section-eyebrow">
                                                YOUR TOKEN NUMBER
                                            </span>

                                            <div className="big-token-number">
                                                #{token.tokenNumber}
                                            </div>
                                        </div>

                                        <span
                                            className={`status-badge ${getStatusClass(token.status)}`}
                                        >
                                            {token.status}
                                        </span>

                                    </div>

                                    <div className="token-details-grid">

                                        <div className="token-detail-card">
                                            <Users size={21} />

                                            <span>Patients ahead</span>

                                            <strong>
                                                {token.patientsAhead ?? 0}
                                            </strong>
                                        </div>

                                        <div className="token-detail-card">
                                            <Clock size={21} />

                                            <span>Estimated wait</span>

                                            <strong>
                                                {token.estimatedWaitMinutes ?? 0} min
                                            </strong>
                                        </div>

                                        <div className="token-detail-card">
                                            <Activity size={21} />

                                            <span>Currently serving</span>

                                            <strong>
                                                {token.currentlyServing
                                                    ? `#${token.currentlyServing}`
                                                    : "None"}
                                            </strong>
                                        </div>

                                    </div>

                                    {/* Suggested departure */}
                                    {token.status === "WAITING" && (
                                        <div className="departure-suggestion">

                                            <h3>When should you leave?</h3>

                                            {(() => {
                                                const suggestion =
                                                    getDepartureSuggestion();

                                                if (!suggestion) {
                                                    return (
                                                        <p>
                                                            Departure estimate will
                                                            appear when queue and
                                                            travel-time information
                                                            are available.
                                                        </p>
                                                    );
                                                }

                                                return (
                                                    <>
                                                        <p>
                                                            Estimated travel time:{" "}
                                                            <strong>
                                                                {suggestion.travelMinutes} minutes
                                                            </strong>
                                                        </p>

                                                        <p>
                                                            Suggested departure:{" "}
                                                            <strong>
                                                                {suggestion.leaveNow
                                                                    ? "You should leave now"
                                                                    : formatClockTime(
                                                                        suggestion.departureTime
                                                                    )}
                                                            </strong>
                                                        </p>

                                                        <small>
                                                            This is an estimate based
                                                            on your current waiting
                                                            time and travel duration.
                                                        </small>
                                                    </>
                                                );
                                            })()}

                                        </div>
                                    )}

                                    <div className="token-message">

                                        {token.status === "WAITING" &&
                                            "Please wait. Your turn will be coming soon."}

                                        {token.status === "CALLED" &&
                                            "Your token has been called! Please proceed to the doctor."}

                                        {token.status === "DONE" &&
                                            "Your consultation is complete. Thank you!"}

                                        {token.status === "SKIPPED" &&
                                            "Your token has been skipped. Please contact the receptionist."}

                                    </div>

                                </div>
                            )}

                        </section>
                    )}

                    <footer className="dashboard-footer">
                        <span>© 2026 QueueCare</span>

                        <span>
                            Your token status refreshes every 5 seconds.
                        </span>
                    </footer>

                </div>
            </main>
        </div>
    );
}

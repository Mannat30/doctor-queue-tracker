
import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
    Stethoscope,
    LayoutDashboard,
    Users,
    Clock,
    CalendarDays,
    Settings,
    LogOut,
    Bell,
    Activity,
    HeartPulse,
    RefreshCw,
    CheckCircle2,
    SkipForward,
    PhoneCall
} from "lucide-react";

import api from "../api/axios";

export default function ReceptionistDashboard() {
    const navigate = useNavigate();

    const [clinics, setClinics] = useState([]);
    const [selectedClinic, setSelectedClinic] = useState(null);
    const [queue, setQueue] = useState([]);

    const getTodayDate = () => {
        const today = new Date();
        const offset = today.getTimezoneOffset();
        return new Date(today.getTime() - offset * 60000).toISOString().split("T")[0];
    };
    const [queueDate, setQueueDate] = useState(getTodayDate);

    const [loading, setLoading] = useState(true);
    const [refreshing, setRefreshing] = useState(false);
    const [actionLoading, setActionLoading] = useState(false);

    const [error, setError] = useState("");
    const [notice, setNotice] = useState("");

    // Daily schedule form state
    const getTodayDate = () => {
        const today = new Date();
        const offset = today.getTimezoneOffset();

        return new Date(today.getTime() - offset * 60000)
            .toISOString()
            .split("T")[0];
    };

    const [scheduleDate, setScheduleDate] = useState(getTodayDate);
    const [openingTime, setOpeningTime] = useState("09:00");
    const [closingTime, setClosingTime] = useState("17:00");
    const [avgConsultTime, setAvgConsultTime] = useState(10);
    const [breakStartTime, setBreakStartTime] = useState("");
    const [breakEndTime, setBreakEndTime] = useState("");
    const [available, setAvailable] = useState(true);

    const [scheduleLoading, setScheduleLoading] = useState(false);
    const [scheduleSaving, setScheduleSaving] = useState(false);
    const [scheduleMessage, setScheduleMessage] = useState("");
    const [scheduleError, setScheduleError] = useState("");

    // Persistently display the saved schedule
    const [savedSchedule, setSavedSchedule] = useState(null);

    // Convert backend time HH:mm:ss to input format HH:mm
    const formatTime = (time) =>
        time ? String(time).substring(0, 5) : "";

    // Automatically hide success message after 3 seconds
    useEffect(() => {
        if (!scheduleMessage) return;

        const timer = setTimeout(() => {
            setScheduleMessage("");
        }, 3000);

        return () => clearTimeout(timer);
    }, [scheduleMessage]);

    // Keep confirmed arrivals during this dashboard session
    const [confirmedArrivalIds, setConfirmedArrivalIds] = useState(
        () => new Set()
    );

    // Fetch patient queue
    const fetchQueue = useCallback(async (clinicId, date, showLoader = false) => {
        if (!clinicId) return;

        if (showLoader) setRefreshing(true);

        try {
            const response = await api.get(
                `/tokens/clinics/${clinicId}/queue`,
                { params: { date } }
            );

            setQueue(
                Array.isArray(response.data) ? response.data : []
            );

            setError("");
        } catch (err) {
            console.error("Queue fetch error:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load today's queue."
            );
        } finally {
            setRefreshing(false);
            setLoading(false);
        }
    }, []);

    // Load receptionist's clinic
    useEffect(() => {
        let active = true;

        const loadClinic = async () => {
            try {
                const response = await api.get("/clinics/my-clinic");

                if (!active) return;

                const clinic = response.data;

                setClinics([clinic]);
                setSelectedClinic(clinic);
                setError("");
            } catch (err) {
                if (!active) return;

                console.error("Clinic fetch error:", err);

                if (err.response?.status === 404) {
                    navigate("/create-clinic", { replace: true });
                    return;
                }

                setError(
                    err.response?.data?.message ||
                    "Unable to load your clinic. Please refresh."
                );

                setLoading(false);
            }
        };

        loadClinic();

        return () => {
            active = false;
        };
    }, [navigate]);

    // Refresh queue every 5 seconds
    useEffect(() => {
        if (!selectedClinic) return;

        setLoading(true);
        fetchQueue(selectedClinic.id, queueDate);

        const intervalId = setInterval(() => {
            fetchQueue(selectedClinic.id, queueDate);
        }, 5000);

        return () => clearInterval(intervalId);
    }, [selectedClinic, queueDate, fetchQueue]);

    // Handle receptionist queue actions
    const performAction = async (action, tokenId = null) => {
        if (!selectedClinic || actionLoading || queueDate !== getTodayDate()) return;

        setActionLoading(true);
        setError("");
        setNotice("");

        try {
            if (action === "call") {
                await api.post(
                    `/tokens/clinics/${selectedClinic.id}/call-next`
                );

                setNotice("Next patient has been called.");
            } else if (action === "skip") {
                await api.put(`/tokens/${tokenId}/skip`);

                setNotice("Patient has been skipped.");
            } else if (action === "done") {
                await api.put(`/tokens/${tokenId}/done`);

                setNotice("Consultation marked as completed.");
            } else if (action === "confirm-arrival") {
                await api.put(
                    `/tokens/${tokenId}/confirm-arrival`
                );

                setConfirmedArrivalIds((previousIds) => {
                    const updatedIds = new Set(previousIds);
                    updatedIds.add(tokenId);
                    return updatedIds;
                });

                setNotice("Patient arrival confirmed successfully.");
            }

            await fetchQueue(selectedClinic.id, queueDate);
        } catch (err) {
            console.error("Queue action error:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.detail ||
                "Action could not be completed."
            );
        } finally {
            setActionLoading(false);
        }
    };

    // Fetch saved schedule for selected clinic and date
    const fetchSchedule = useCallback(async (clinicId, date) => {
        if (!clinicId || !date) return;

        setScheduleLoading(true);
        setSavedSchedule(null);
        setScheduleMessage("");
        setScheduleError("");

        try {
            const response = await api.get(
                `/schedules/clinics/${clinicId}`,
                { params: { date } }
            );

            const schedule = response.data;

            setSavedSchedule(schedule);
            setOpeningTime(formatTime(schedule.openingTime) || "09:00");
            setClosingTime(formatTime(schedule.closingTime) || "17:00");
            setAvgConsultTime(schedule.avgConsultTime ?? 10);
            setBreakStartTime(formatTime(schedule.breakStartTime));
            setBreakEndTime(formatTime(schedule.breakEndTime));
            setAvailable(schedule.available ?? true);
        } catch (err) {
            if (err.response?.status === 404) {
                // No saved schedule for this date yet
                setSavedSchedule(null);
                setOpeningTime("09:00");
                setClosingTime("17:00");
                setAvgConsultTime(10);
                setBreakStartTime("");
                setBreakEndTime("");
                setAvailable(true);
            } else {
                setScheduleError(
                    err.response?.data?.message ||
                    "Unable to load clinic schedule."
                );
            }
        } finally {
            setScheduleLoading(false);
        }
    }, []);

    // Reload schedule when clinic or date changes
    useEffect(() => {
        if (!selectedClinic || !scheduleDate) return;

        fetchSchedule(selectedClinic.id, scheduleDate);
    }, [selectedClinic, scheduleDate, fetchSchedule]);

    // Save daily schedule
    const saveSchedule = async () => {
        if (!selectedClinic || scheduleSaving) return;

        setScheduleMessage("");
        setScheduleError("");

        if (
            !scheduleDate ||
            !openingTime ||
            !closingTime ||
            !avgConsultTime ||
            Number(avgConsultTime) < 1
        ) {
            setScheduleError(
                "Please enter a date, opening time, closing time and valid consultation duration."
            );
            return;
        }

        if (openingTime >= closingTime) {
            setScheduleError(
                "Closing time must be later than opening time."
            );
            return;
        }

        if (Boolean(breakStartTime) !== Boolean(breakEndTime)) {
            setScheduleError(
                "Please provide both break timings, or leave both empty."
            );
            return;
        }

        if (
            breakStartTime &&
            (
                breakStartTime < openingTime ||
                breakEndTime > closingTime ||
                breakStartTime >= breakEndTime
            )
        ) {
            setScheduleError(
                "Break must start after opening, end before closing, and have a valid duration."
            );
            return;
        }

        setScheduleSaving(true);

        try {
            const payload = {
                scheduleDate,

                openingTime:
                    openingTime.length === 5
                        ? `${openingTime}:00`
                        : openingTime,

                closingTime:
                    closingTime.length === 5
                        ? `${closingTime}:00`
                        : closingTime,

                avgConsultTime: Number(avgConsultTime),

                breakStartTime: breakStartTime
                    ? (
                        breakStartTime.length === 5
                            ? `${breakStartTime}:00`
                            : breakStartTime
                    )
                    : null,

                breakEndTime: breakEndTime
                    ? (
                        breakEndTime.length === 5
                            ? `${breakEndTime}:00`
                            : breakEndTime
                    )
                    : null,

                available
            };

            const response = await api.put("/schedules", payload);

            const saved = response.data;

            // Keep the saved schedule visible after success message disappears
            setSavedSchedule(saved);

            setOpeningTime(formatTime(saved.openingTime));
            setClosingTime(formatTime(saved.closingTime));
            setAvgConsultTime(saved.avgConsultTime);
            setBreakStartTime(formatTime(saved.breakStartTime));
            setBreakEndTime(formatTime(saved.breakEndTime));
            setAvailable(saved.available);

            setScheduleMessage("Schedule saved successfully!");
        } catch (err) {
            console.error(
                "Schedule save error:",
                err.response?.data || err
            );

            setScheduleError(
                err.response?.data?.message ||
                err.response?.data?.detail ||
                "Unable to save clinic schedule."
            );
        } finally {
            setScheduleSaving(false);
        }
    };

    // Logout
    const handleLogout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("role");
        localStorage.removeItem("email");

        navigate("/login");
    };

    const email = localStorage.getItem("email") || "Receptionist";
    const firstName = email.split("@")[0];

    // Queue statistics
    const waitingCount = queue.filter(
        (token) => token.status === "WAITING"
    ).length;

    const calledToken = queue.find(
        (token) => token.status === "CALLED"
    );

    const completedCount = queue.filter(
        (token) => token.status === "DONE"
    ).length;

    const skippedCount = queue.filter(
        (token) => token.status === "SKIPPED"
    ).length;

    const canCallNext =
        waitingCount > 0 &&
        !calledToken &&
        !actionLoading;

    // Status badge styling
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

    return (
        <div className="dashboard-layout">

            {/* Sidebar */}
            <aside className="sidebar">

                <div className="sidebar-brand">
                    <div className="brand-icon">
                        <Stethoscope size={23} />
                    </div>
                    <span>QueueCare</span>
                </div>

                <div className="sidebar-label">
                    WORKSPACE
                </div>

                <nav className="sidebar-nav">
                    <a className="sidebar-link active" href="#overview">
                        <LayoutDashboard size={19} />
                        Overview
                    </a>

                    <a className="sidebar-link" href="#queue">
                        <Users size={19} />
                        Patient queue
                    </a>

                    <a className="sidebar-link" href="#clinic">
                        <HeartPulse size={19} />
                        My clinic
                    </a>
                </nav>

                <div className="sidebar-bottom">

                    <div className="sidebar-label">
                        PREFERENCES
                    </div>

                    <a className="sidebar-link" href="#settings">
                        <Settings size={19} />
                        Settings
                    </a>

                    <div className="sidebar-user">

                        <div className="avatar">
                            {firstName.charAt(0).toUpperCase()}
                        </div>

                        <div className="user-details">
                            <strong>{firstName}</strong>
                            <span>Receptionist</span>
                        </div>

                        <button
                            className="icon-button logout-icon"
                            onClick={handleLogout}
                            title="Logout"
                        >
                            <LogOut size={18} />
                        </button>

                    </div>
                </div>
            </aside>

            {/* Main dashboard */}
            <main className="dashboard-main" id="overview">

                {/* Topbar */}
                <header className="dashboard-topbar">

                    <div className="breadcrumb">
                        Workspace <span>›</span>
                        <strong>Overview</strong>
                    </div>

                    <div className="topbar-actions">

                        <span className="today-label">
                            <CalendarDays size={17} />

                            {new Date().toLocaleDateString("en-IN", {
                                day: "numeric",
                                month: "short",
                                year: "numeric"
                            })}
                        </span>

                        <button
                            className="icon-button"
                            title="Notifications"
                        >
                            <Bell size={19} />
                        </button>

                        <div className="avatar top-avatar">
                            {firstName.charAt(0).toUpperCase()}
                        </div>

                    </div>
                </header>

                <div className="dashboard-content">

                    {/* Welcome section */}
                    <section className="welcome-row">

                        <div>
                            <span className="section-eyebrow">
                                CLINIC WORKSPACE
                            </span>

                            <h1>
                                Good day, {firstName} <span>✦</span>
                            </h1>

                            <p>
                                Here's what's happening at your clinic today.
                            </p>
                        </div>

                        <button
                            className="secondary-button"
                            onClick={() =>
                                selectedClinic &&
                                fetchQueue(selectedClinic.id, queueDate, true)
                            }
                            disabled={refreshing}
                        >
                            <RefreshCw
                                size={17}
                                className={refreshing ? "spin" : ""}
                            />
                            Refresh
                        </button>

                    </section>

                    {/* General messages */}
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

                    {/* Statistics */}
                    <section className="stats-grid">

                        <div className="stat-card">
                            <div className="stat-icon blue">
                                <Users size={21} />
                            </div>

                            <span className="stat-label">
                                Total patients today
                            </span>

                            <strong>{queue.length}</strong>

                            <small>Today's booked tokens</small>
                        </div>

                        <div className="stat-card">
                            <div className="stat-icon orange">
                                <Clock size={21} />
                            </div>

                            <span className="stat-label">
                                Waiting patients
                            </span>

                            <strong>{waitingCount}</strong>

                            <small>Patients awaiting their turn</small>
                        </div>

                        <div className="stat-card">
                            <div className="stat-icon green">
                                <Activity size={21} />
                            </div>

                            <span className="stat-label">
                                Currently serving
                            </span>

                            <strong>
                                {calledToken
                                    ? `#${calledToken.tokenNumber}`
                                    : "None"}
                            </strong>

                            <small>
                                {calledToken
                                    ? calledToken.patientName
                                    : "No patient being served"}
                            </small>
                        </div>

                        <div className="stat-card">
                            <div className="stat-icon purple">
                                <HeartPulse size={21} />
                            </div>

                            <span className="stat-label">
                                Completed today
                            </span>

                            <strong>{completedCount}</strong>

                            <small>{skippedCount} skipped</small>
                        </div>

                    </section>

                    {/* Clinic and queue controls */}
                    <section className="dashboard-grid">

                        {/* Clinic information */}
                        <div className="panel clinic-panel" id="clinic">

                            <div className="panel-heading">

                                <div>
                                    <span className="section-eyebrow">
                                        YOUR WORKPLACE
                                    </span>

                                    <h2>Clinic information</h2>
                                </div>

                                <span className="live-status">
                                    <span />
                                    Connected
                                </span>

                            </div>

                            {clinics.map((clinic) => (
                                <article
                                    className="clinic-info-card"
                                    key={clinic.id}
                                >

                                    <div className="clinic-symbol">
                                        <Stethoscope size={25} />
                                    </div>

                                    <div className="clinic-info">

                                        <h3>{clinic.name}</h3>

                                        <p>{clinic.doctorName}</p>

                                        <div className="clinic-meta">
                                            <span>
                                                <Clock size={15} />
                                                {clinic.avgConsultTime} min per patient
                                            </span>
                                        </div>

                                    </div>

                                </article>
                            ))}

                            {/* Daily clinic schedule */}
                            <div className="daily-schedule-panel">

                                <div className="panel-heading">
                                    <div>
                                        <span className="section-eyebrow">
                                            CLINIC TIMINGS
                                        </span>

                                        <h2>Daily schedule</h2>

                                        <p className="panel-description">
                                            Set the clinic's working hours, consultation duration and break.
                                        </p>
                                    </div>
                                </div>

                                {scheduleLoading ? (
                                    <div className="empty-state">
                                        <RefreshCw
                                            className="spin"
                                            size={22}
                                        />
                                        <p>Loading schedule...</p>
                                    </div>
                                ) : (
                                    <>
                                        <div className="schedule-form-grid">

                                            <div className="schedule-field">
                                                <label htmlFor="scheduleDate">
                                                    Schedule date
                                                </label>

                                                <input
                                                    id="scheduleDate"
                                                    type="date"
                                                    value={scheduleDate}
                                                    onChange={(e) => {
                                                        setScheduleDate(e.target.value);
                                                        setScheduleMessage("");
                                                        setScheduleError("");
                                                    }}
                                                />
                                            </div>

                                            <div className="schedule-field">
                                                <label htmlFor="openingTime">
                                                    Opening time
                                                </label>

                                                <input
                                                    id="openingTime"
                                                    type="time"
                                                    value={openingTime}
                                                    onChange={(e) =>
                                                        setOpeningTime(e.target.value)
                                                    }
                                                />
                                            </div>

                                            <div className="schedule-field">
                                                <label htmlFor="closingTime">
                                                    Closing time
                                                </label>

                                                <input
                                                    id="closingTime"
                                                    type="time"
                                                    value={closingTime}
                                                    onChange={(e) =>
                                                        setClosingTime(e.target.value)
                                                    }
                                                />
                                            </div>

                                            <div className="schedule-field">
                                                <label htmlFor="avgConsultTime">
                                                    Consultation duration (minutes)
                                                </label>

                                                <input
                                                    id="avgConsultTime"
                                                    type="number"
                                                    min="1"
                                                    value={avgConsultTime}
                                                    onChange={(e) =>
                                                        setAvgConsultTime(e.target.value)
                                                    }
                                                />
                                            </div>

                                            <div className="schedule-field">
                                                <label htmlFor="breakStartTime">
                                                    Break starts (optional)
                                                </label>

                                                <input
                                                    id="breakStartTime"
                                                    type="time"
                                                    value={breakStartTime}
                                                    onChange={(e) =>
                                                        setBreakStartTime(e.target.value)
                                                    }
                                                />
                                            </div>

                                            <div className="schedule-field">
                                                <label htmlFor="breakEndTime">
                                                    Break ends (optional)
                                                </label>

                                                <input
                                                    id="breakEndTime"
                                                    type="time"
                                                    value={breakEndTime}
                                                    onChange={(e) =>
                                                        setBreakEndTime(e.target.value)
                                                    }
                                                />
                                            </div>

                                        </div>

                                        <label className="schedule-availability">
                                            <input
                                                type="checkbox"
                                                checked={available}
                                                onChange={(e) =>
                                                    setAvailable(e.target.checked)
                                                }
                                            />

                                            Clinic available on this date
                                        </label>

                                        <button
                                            className="call-next-button"
                                            onClick={saveSchedule}
                                            disabled={scheduleSaving}
                                        >
                                            {scheduleSaving
                                                ? "Saving schedule..."
                                                : "Save daily schedule"}
                                        </button>

                                        {/* Small temporary success message */}
                                        {scheduleMessage && (
                                            <p
                                                className="schedule-feedback schedule-success"
                                                role="status"
                                            >
                                                <CheckCircle2 size={15} />
                                                {scheduleMessage}
                                            </p>
                                        )}

                                        {/* Small error message */}
                                        {scheduleError && (
                                            <p
                                                className="schedule-feedback schedule-failure"
                                                role="alert"
                                            >
                                                {scheduleError}
                                            </p>
                                        )}

                                        {/* Saved timings stay visible */}
                                        {savedSchedule && (
                                            <div className="saved-schedule-card">

                                                <h3>
                                                    Clinic timings for {scheduleDate}
                                                </h3>

                                                <p>
                                                    <strong>Opening:</strong>{" "}
                                                    {formatTime(savedSchedule.openingTime)}
                                                </p>

                                                <p>
                                                    <strong>Closing:</strong>{" "}
                                                    {formatTime(savedSchedule.closingTime)}
                                                </p>

                                                <p>
                                                    <strong>Consultation:</strong>{" "}
                                                    {savedSchedule.avgConsultTime} minutes per patient
                                                </p>

                                                <p>
                                                    <strong>Break:</strong>{" "}
                                                    {savedSchedule.breakStartTime
                                                        ? `${formatTime(savedSchedule.breakStartTime)} - ${formatTime(savedSchedule.breakEndTime)}`
                                                        : "No break"}
                                                </p>

                                                <p>
                                                    <strong>Availability:</strong>{" "}
                                                    {savedSchedule.available
                                                        ? "Available"
                                                        : "Unavailable"}
                                                </p>

                                            </div>
                                        )}

                                    </>
                                )}

                            </div>

                        </div>

                        {/* Queue controls */}
                        <div className="panel quick-panel">

                            <span className="section-eyebrow">
                                QUEUE CONTROL
                            </span>

                            <h2>Manage patient flow</h2>

                            <p className="panel-description">
                                Call the next waiting patient when the doctor is ready.
                            </p>

                            <div className="current-patient-box">

                                <div className="current-patient-top">
                                    <span>NOW SERVING</span>

                                    <span className="live-status">
                                        <span />
                                        Live
                                    </span>
                                </div>

                                {calledToken ? (
                                    <>
                                        <strong className="current-token">
                                            #{calledToken.tokenNumber}
                                        </strong>

                                        <p>{calledToken.patientName}</p>

                                        <button
                                            className="done-button full-button"
                                            disabled={actionLoading}
                                            onClick={() =>
                                                performAction(
                                                    "done",
                                                    calledToken.id
                                                )
                                            }
                                        >
                                            <CheckCircle2 size={17} />
                                            Mark consultation done
                                        </button>

                                        <button
                                            className="skip-button full-button"
                                            disabled={actionLoading}
                                            onClick={() =>
                                                performAction(
                                                    "skip",
                                                    calledToken.id
                                                )
                                            }
                                        >
                                            <SkipForward size={17} />
                                            Skip this patient
                                        </button>
                                    </>
                                ) : (
                                    <>
                                        <div className="no-current-token">
                                            —
                                        </div>

                                        <p>
                                            No patient is currently being served.
                                        </p>
                                    </>
                                )}

                            </div>

                            <button
                                className="call-next-button"
                                disabled={!canCallNext}
                                onClick={() => performAction("call")}
                            >
                                <PhoneCall size={18} />

                                {actionLoading
                                    ? "Please wait..."
                                    : "Call next patient"}
                            </button>

                            {!calledToken && waitingCount === 0 && (
                                <p className="queue-hint">
                                    There are no waiting patients right now.
                                </p>
                            )}

                        </div>

                    </section>

                    {/* Patient queue table */}
                    <section className="panel queue-panel" id="queue">

                        <div className="panel-heading">

                            <div>
                                <span className="section-eyebrow">
                                    APPOINTMENTS
                                </span>

                                <h2>Patient queue</h2>
                            </div>

                            <div className="queue-date-controls">
                                <label htmlFor="queueDate">Appointment date</label>
                                <input
                                    id="queueDate"
                                    type="date"
                                    min={getTodayDate()}
                                    value={queueDate}
                                    onChange={(event) => setQueueDate(event.target.value)}
                                />
                                <span className="queue-count">{queue.length} patients</span>
                            </div>

                        </div>

                        {loading ? (
                            <div className="empty-state">
                                <RefreshCw
                                    className="spin"
                                    size={22}
                                />
                                <p>Loading appointments for {queueDate}...</p>
                            </div>
                        ) : queue.length === 0 ? (
                            <div className="empty-state">
                                <Users size={32} />

                                <h3>No patients in the queue</h3>

                                <p>
                                    No bookings found for {queueDate}.
                                </p>
                            </div>
                        ) : (
                            <div className="table-scroll">

                                <table className="queue-table">

                                    <thead>
                                    <tr>
                                        <th>Token</th>
                                        <th>Patient name</th>
                                        <th>Booking date</th>
                                        <th>Status</th>
                                        <th>Arrival</th>
                                        <th>Action</th>
                                    </tr>
                                    </thead>

                                    <tbody>

                                    {queue.map((token) => {
                                        const arrivalConfirmed =
                                            confirmedArrivalIds.has(token.id);

                                        return (
                                            <tr key={token.id}>

                                                <td>
                                                    <strong className="token-number">
                                                        #{token.tokenNumber}
                                                    </strong>
                                                </td>

                                                <td className="patient-name">
                                                    {token.patientName}
                                                </td>

                                                <td>
                                                    {token.bookingDate}
                                                </td>

                                                <td>
                                                        <span
                                                            className={`status-badge ${getStatusClass(token.status)}`}
                                                        >
                                                            {token.status}
                                                        </span>
                                                </td>

                                                <td>
                                                    {token.status === "WAITING" &&
                                                    arrivalConfirmed ? (
                                                        <span className="arrival-confirmed">
                                                                <CheckCircle2 size={14} />
                                                                Confirmed
                                                            </span>
                                                    ) : token.status === "WAITING" ? (
                                                        <span className="arrival-pending">
                                                                Not confirmed
                                                            </span>
                                                    ) : (
                                                        <span className="muted-action">
                                                                —
                                                            </span>
                                                    )}
                                                </td>

                                                <td>

                                                    {token.status === "WAITING" && (
                                                        {queueDate === getTodayDate() ? (
                                                        <div className="queue-actions">

                                                            {arrivalConfirmed ? (
                                                                <span className="arrival-confirmed">
                                                                        <CheckCircle2 size={14} />
                                                                        Arrival confirmed
                                                                    </span>
                                                            ) : (
                                                                <button
                                                                    className="table-action done-action"
                                                                    disabled={actionLoading}
                                                                    onClick={() =>
                                                                        performAction(
                                                                            "confirm-arrival",
                                                                            token.id
                                                                        )
                                                                    }
                                                                >
                                                                    <CheckCircle2 size={14} />
                                                                    Confirm arrival
                                                                </button>
                                                            )}

                                                            <button
                                                                className="table-action skip-action"
                                                                disabled={actionLoading}
                                                                onClick={() =>
                                                                    performAction(
                                                                        "skip",
                                                                        token.id
                                                                    )
                                                                }
                                                            >
                                                                <SkipForward size={14} />
                                                                Skip
                                                            </button>

                                                        </div>
                                                    )}

                                                    ) : <span className="muted-action">Future booking — actions available on appointment day</span>}
                                                    {queueDate === getTodayDate() && token.status === "CALLED" && (
                                                        <button
                                                            className="table-action done-action"
                                                            disabled={actionLoading}
                                                            onClick={() =>
                                                                performAction(
                                                                    "done",
                                                                    token.id
                                                                )
                                                            }
                                                        >
                                                            <CheckCircle2 size={14} />
                                                            Done
                                                        </button>
                                                    )}

                                                    {(token.status === "DONE" ||
                                                        token.status === "SKIPPED") && (
                                                        <span className="muted-action">
                                                                —
                                                            </span>
                                                    )}

                                                </td>

                                            </tr>
                                        );
                                    })}

                                    </tbody>

                                </table>

                            </div>
                        )}

                    </section>

                    {/* Footer */}
                    <footer className="dashboard-footer">
                        <span>© 2026 QueueCare</span>

                        <span>
                            Queue automatically refreshes every 5 seconds.
                        </span>
                    </footer>

                </div>
            </main>
        </div>
    );
}

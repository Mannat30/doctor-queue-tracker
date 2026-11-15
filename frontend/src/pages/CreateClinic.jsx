
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
    Stethoscope, Building2, UserRound, Clock,
    ArrowRight, ShieldCheck
} from "lucide-react";
import api from "../api/axios";

export default function CreateClinic() {
    const navigate = useNavigate();

    const [form, setForm] = useState({
        name: "",
        doctorName: "",
        avgConsultTime: 10
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            await api.post("/clinics", {
                ...form,
                avgConsultTime: Number(form.avgConsultTime)
            });

            navigate("/receptionist", { replace: true });
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to create clinic. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="create-clinic-page">
            <div className="create-clinic-card">
                <div className="create-clinic-brand">
                    <div className="brand-icon">
                        <Stethoscope size={24} />
                    </div>
                    <span>QueueCare</span>
                </div>

                <div className="create-clinic-heading">
                    <div className="create-clinic-icon">
                        <Building2 size={27} />
                    </div>

                    <span className="section-eyebrow">RECEPTIONIST WORKSPACE</span>
                    <h1>Set up your clinic</h1>
                    <p>
                        Add your clinic details to get started with smarter
                        patient queue management.
                    </p>
                </div>

                {error && <div className="form-error">{error}</div>}

                <form onSubmit={handleSubmit} className="auth-form">
                    <label htmlFor="clinicName">Clinic name</label>
                    <div className="input-wrap">
                        <Building2 size={19} />
                        <input
                            id="clinicName"
                            name="name"
                            placeholder="e.g. City Care Clinic"
                            value={form.name}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <label htmlFor="doctorName">Doctor name</label>
                    <div className="input-wrap">
                        <UserRound size={19} />
                        <input
                            id="doctorName"
                            name="doctorName"
                            placeholder="e.g. Dr. Sharma"
                            value={form.doctorName}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <label htmlFor="avgConsultTime">
                        Average consultation time (minutes)
                    </label>
                    <div className="input-wrap">
                        <Clock size={19} />
                        <input
                            id="avgConsultTime"
                            name="avgConsultTime"
                            type="number"
                            min="1"
                            max="120"
                            value={form.avgConsultTime}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <button
                        className="primary-auth-btn"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? "Creating clinic..." : "Create my clinic"}
                        {!loading && <ArrowRight size={19} />}
                    </button>
                </form>

                <div className="secure-note">
                    <ShieldCheck size={16} />
                    Your clinic will be linked to your receptionist account.
                </div>
            </div>
        </div>
    );
}

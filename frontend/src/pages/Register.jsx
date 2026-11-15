
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
    Stethoscope, User, Mail, Lock, ArrowRight, ShieldCheck, UserRound
} from "lucide-react";
import api from "../api/axios";

export default function Register() {
    const navigate = useNavigate();

    const [form, setForm] = useState({
        name: "",
        email: "",
        password: "",
        role: "PATIENT"
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setSuccess("");
        setLoading(true);

        try {
            await api.post("/auth/register", form);
            setSuccess("Account created successfully! Redirecting to sign in...");
            setTimeout(() => navigate("/login"), 1200);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Registration failed. Please check your details and try again."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">
            <section className="auth-visual">
                <div className="brand">
                    <div className="brand-icon"><Stethoscope size={25} /></div>
                    <span>QueueCare</span>
                </div>

                <div className="visual-content">
                    <span className="eyebrow">YOUR HEALTHCARE JOURNEY</span>
                    <h1>Better care<br />starts here.</h1>
                    <p>
                        Join a smarter clinic experience. Manage appointments,
                        track queues, and spend less time waiting.
                    </p>

                    <div className="visual-feature">
                        <ShieldCheck size={20} />
                        <span>One account. A smoother clinic experience.</span>
                    </div>
                </div>

                <div className="visual-footer">
                    <span>Healthcare, without the waiting room chaos.</span>
                    <span>© 2026 QueueCare</span>
                </div>
                <div className="visual-orb orb-one" />
                <div className="visual-orb orb-two" />
            </section>

            <section className="auth-form-section">
                <div className="auth-form-wrap">
                    <div className="mobile-brand">
                        <div className="brand-icon"><Stethoscope size={22} /></div>
                        <span>QueueCare</span>
                    </div>

                    <div className="form-heading">
                        <span className="form-kicker">GET STARTED</span>
                        <h2>Create your account</h2>
                        <p>Fill in your details to join QueueCare.</p>
                    </div>

                    {error && <div className="form-error">{error}</div>}
                    {success && <div className="form-success">{success}</div>}

                    <form onSubmit={handleSubmit} className="auth-form">
                        <label htmlFor="name">Full name</label>
                        <div className="input-wrap">
                            <User size={19} />
                            <input
                                id="name"
                                name="name"
                                placeholder="Enter your full name"
                                value={form.name}
                                onChange={handleChange}
                                autoComplete="name"
                                required
                            />
                        </div>

                        <label htmlFor="email">Email address</label>
                        <div className="input-wrap">
                            <Mail size={19} />
                            <input
                                id="email"
                                type="email"
                                name="email"
                                placeholder="you@example.com"
                                value={form.email}
                                onChange={handleChange}
                                autoComplete="email"
                                required
                            />
                        </div>

                        <label htmlFor="password">Password</label>
                        <div className="input-wrap">
                            <Lock size={19} />
                            <input
                                id="password"
                                type="password"
                                name="password"
                                placeholder="Create a password"
                                value={form.password}
                                onChange={handleChange}
                                autoComplete="new-password"
                                minLength={6}
                                required
                            />
                        </div>

                        <label htmlFor="role">I am registering as</label>
                        <div className="input-wrap select-wrap">
                            <UserRound size={19} />
                            <select
                                id="role"
                                name="role"
                                value={form.role}
                                onChange={handleChange}
                            >
                                <option value="PATIENT">Patient</option>
                                <option value="RECEPTIONIST">Receptionist</option>
                            </select>
                        </div>

                        <button className="primary-auth-btn" disabled={loading}>
                            {loading ? "Creating account..." : "Create account"}
                            {!loading && <ArrowRight size={19} />}
                        </button>
                    </form>

                    <p className="auth-switch">
                        Already have an account? <Link to="/login">Sign in</Link>
                    </p>

                    <div className="secure-note">
                        <ShieldCheck size={16} />
                        Your information is handled securely.
                    </div>
                </div>
            </section>
        </div>
    );
}

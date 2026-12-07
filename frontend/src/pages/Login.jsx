
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
    Stethoscope,
    Mail,
    Lock,
    ArrowRight,
    ShieldCheck
} from "lucide-react";
import api from "../api/axios";

export default function Login() {
    const navigate = useNavigate();

    const [form, setForm] = useState({
        email: "",
        password: ""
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
            const response = await api.post("/auth/login", form);

            localStorage.setItem("token", response.data.token);
            localStorage.setItem("role", response.data.role);
            localStorage.setItem("email", response.data.email);

            if (response.data.role === "RECEPTIONIST") {
                navigate("/receptionist");
            } else if (response.data.role === "PATIENT") {
                navigate("/patient");
            } else {
                setError("Unknown account role.");
            }

        } catch (err) {
            const status = err.response?.status;

            if (status === 401) {
                setError("Incorrect email or password. Please try again.");
            } else if (status === 400) {
                setError("Please check your login details.");
            } else if (status >= 500) {
                setError("Server error. Please try again later.");
            } else if (!err.response) {
                setError("Unable to connect to server. Please try again.");
            } else {
                setError("Unable to sign in. Please try again.");
            }
        }

        finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">

            <section className="auth-visual">

                <div className="brand">
                    <div className="brand-icon">
                        <Stethoscope size={25} />
                    </div>
                    <span>QueueCare</span>
                </div>

                <div className="visual-content">
                    <span className="eyebrow">SMARTER HEALTHCARE</span>

                    <h1>
                        Less waiting.
                        <br />
                        More caring.
                    </h1>

                    <p>
                        A simpler way to manage clinic queues and make every
                        patient visit smoother.
                    </p>

                    <div className="visual-feature">
                        <ShieldCheck size={20} />
                        <span>
                            Secure access to your healthcare workspace
                        </span>
                    </div>
                </div>

                <div className="visual-footer">
                    <span>
                        Healthcare, without the waiting room chaos.
                    </span>
                    <span>© 2026 QueueCare</span>
                </div>

                <div className="visual-orb orb-one" />
                <div className="visual-orb orb-two" />

            </section>

            <section className="auth-form-section">

                <div className="auth-form-wrap">

                    <div className="mobile-brand">
                        <div className="brand-icon">
                            <Stethoscope size={22} />
                        </div>
                        <span>QueueCare</span>
                    </div>

                    <div className="form-heading">
                        <span className="form-kicker">
                            WELCOME BACK
                        </span>

                        <h2>Sign in to your account</h2>

                        <p>
                            Enter your details to continue to your workspace.
                        </p>
                    </div>

                    {error && (
                        <div className="form-error" role="alert">
                            {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit} className="auth-form">

                        <label htmlFor="email">
                            Email address
                        </label>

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

                        <label htmlFor="password">
                            Password
                        </label>

                        <div className="input-wrap">
                            <Lock size={19} />

                            <input
                                id="password"
                                type="password"
                                name="password"
                                placeholder="Enter your password"
                                value={form.password}
                                onChange={handleChange}
                                autoComplete="current-password"
                                required
                            />
                        </div>

                        <button
                            type="submit"
                            className="primary-auth-btn"
                            disabled={loading}
                        >
                            {loading ? "Signing in..." : "Sign in"}

                            {!loading && <ArrowRight size={19} />}
                        </button>

                    </form>

                    <p className="auth-switch">
                        Don't have an account?{" "}
                        <Link to="/register">
                            Create account
                        </Link>
                    </p>

                    <div className="secure-note">
                        <ShieldCheck size={16} />
                        Your account is protected with secure authentication.
                    </div>

                </div>

            </section>

        </div>
    );
}

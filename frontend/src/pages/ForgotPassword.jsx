
import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./ForgotPassword.css";

const API_BASE_URL = "http://localhost:8080";

function ForgotPassword() {
    const navigate = useNavigate();

    const [step, setStep] = useState(1);

    const [email, setEmail] = useState("");
    const [otp, setOtp] = useState("");
    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    // STEP 1: Send OTP
    const handleSendOtp = async (e) => {
        e.preventDefault();

        setMessage("");
        setError("");

        if (!email.trim()) {
            setError("Please enter your email address.");
            return;
        }

        try {
            setLoading(true);

            const response = await fetch(
                `${API_BASE_URL}/api/auth/forgot-password/send-otp`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        email: email.trim()
                    })
                }
            );

            const responseText = await response.text();

            if (!response.ok) {
                throw new Error(responseText || "Unable to send OTP.");
            }

            setMessage(responseText);
            setStep(2);

        } catch (err) {
            setError(err.message || "Something went wrong.");
        } finally {
            setLoading(false);
        }
    };

    // STEP 2: Verify OTP and reset password
    const handleResetPassword = async (e) => {
        e.preventDefault();

        setMessage("");
        setError("");

        if (!/^[0-9]{6}$/.test(otp)) {
            setError("OTP must contain exactly 6 digits.");
            return;
        }

        if (newPassword !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        if (!/^(?=.*[A-Za-z])(?=.*\d).{8,64}$/.test(newPassword)) {
            setError(
                "Password must be 8-64 characters and contain a letter and a digit."
            );
            return;
        }

        try {
            setLoading(true);

            const response = await fetch(
                `${API_BASE_URL}/api/auth/forgot-password/reset`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        email: email.trim(),
                        otp: otp,
                        newPassword: newPassword
                    })
                }
            );

            const responseText = await response.text();

            if (!response.ok) {
                throw new Error(responseText || "Password reset failed.");
            }

            setMessage(
                "Password reset successfully! Redirecting to login..."
            );

            setTimeout(() => {
                navigate("/login");
            }, 2000);

        } catch (err) {
            setError(err.message || "Something went wrong.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="forgot-page">

            <div className="forgot-card">

                <div className="forgot-icon">
                    🔐
                </div>

                <h2>Forgot Password?</h2>

                <p className="forgot-description">
                    {step === 1
                        ? "Enter your registered email address to receive a password reset OTP."
                        : "Enter the OTP sent to your email and create your new password."}
                </p>

                {error && (
                    <div className="forgot-error">
                        {error}
                    </div>
                )}

                {message && (
                    <div className="forgot-success">
                        {message}
                    </div>
                )}

                {step === 1 && (
                    <form onSubmit={handleSendOtp}>

                        <label>Email Address</label>

                        <input
                            type="email"
                            placeholder="Enter your registered email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            required
                        />

                        <button
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? "Sending OTP..." : "Send OTP"}
                        </button>

                    </form>
                )}

                {step === 2 && (
                    <form onSubmit={handleResetPassword}>

                        <label>Email Address</label>

                        <input
                            type="email"
                            value={email}
                            readOnly
                        />

                        <label>Enter OTP</label>

                        <input
                            type="text"
                            placeholder="Enter 6-digit OTP"
                            value={otp}
                            onChange={(e) =>
                                setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))
                            }
                            maxLength="6"
                            required
                        />

                        <label>New Password</label>

                        <input
                            type="password"
                            placeholder="Enter new password"
                            value={newPassword}
                            onChange={(e) => setNewPassword(e.target.value)}
                            required
                        />

                        <label>Confirm New Password</label>

                        <input
                            type="password"
                            placeholder="Confirm new password"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                            required
                        />

                        <button
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? "Resetting Password..." : "Reset Password"}
                        </button>

                        <button
                            type="button"
                            className="back-button"
                            onClick={() => {
                                setStep(1);
                                setOtp("");
                                setNewPassword("");
                                setConfirmPassword("");
                                setMessage("");
                                setError("");
                            }}
                        >
                            Change Email
                        </button>

                    </form>
                )}

                <div className="forgot-footer">
                    Remember your password?
                    {" "}
                    <Link to="/login">Back to Login</Link>
                </div>

            </div>

        </div>
    );
}

export default ForgotPassword;


import Chatbot from "../components/Chatbot";
import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
    FaTicket,
    FaCircleCheck,
    FaClockRotateLeft,
    FaPlus,
    FaRobot
} from "react-icons/fa6";

import { notificationApi, tokenApi } from "../api";
import { errorMessage } from "../api/axios";
import { useAuth } from "../context/AuthContext";
import useSocket from "../services/useSocket";

import AlertMessage from "../components/AlertMessage";
import Loader from "../components/Loader";
import PageHeader from "../components/PageHeader";
import StatCard from "../components/StatCard";
import StatusBadge from "../components/StatusBadge";
import Toasts from "../components/Toasts";

export default function CustomerDashboard() {

    const { user } = useAuth();

    const [active, setActive] = useState([]);
    const [all, setAll] = useState([]);
    const [notes, setNotes] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [toasts, setToasts] = useState([]);

    const load = useCallback(async () => {
        try {
            const [a, h, n] = await Promise.all([
                tokenApi.myActive(),
                tokenApi.my(),
                notificationApi.my()
            ]);

            setActive(a);
            setAll(h);
            setNotes(n);
            setError("");

        } catch (e) {
            setError(errorMessage(e));

        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        load();
    }, [load]);

    const connected = useSocket([{
        destination: `/topic/customer/${user.userId}`,
        handler: (msg) => {
            setToasts(t => [
                ...t,
                {
                    id: Date.now() + Math.random(),
                    message: msg.message
                }
            ]);

            load();
        }
    }]);

    if (loading) return <Loader />;

    const completed = all.filter(
        t => t.status === "COMPLETED"
    ).length;

    return (
        <div className="container py-4">

            <Toasts
                items={toasts}
                onDismiss={(id) =>
                    setToasts(t => t.filter(x => x.id !== id))
                }
            />

            <PageHeader
                title={`Hello, ${user.fullName}`}
                subtitle="Your queue activity at a glance"
            >
                <span className="small text-secondary">
                    <span className={`live-dot ${connected ? "on" : ""}`} />
                    {connected ? "Live" : "Offline"}
                </span>

                <Link
                    to="/customer/select-service"
                    className="btn btn-primary"
                >
                    <FaPlus className="me-1" /> New token
                </Link>
            </PageHeader>

            <AlertMessage
                message={error}
                onClose={() => setError("")}
            />

            {/* Dashboard statistics */}

            <div className="row g-3 mb-4">

                <div className="col-sm-6 col-lg-4">
                    <StatCard
                        title="Active tokens"
                        value={active.length}
                        icon={<FaTicket />}
                    />
                </div>

                <div className="col-sm-6 col-lg-4">
                    <StatCard
                        title="Completed visits"
                        value={completed}
                        icon={<FaCircleCheck />}
                        color="#198754"
                    />
                </div>

                <div className="col-sm-6 col-lg-4">
                    <StatCard
                        title="Total tokens"
                        value={all.length}
                        icon={<FaClockRotateLeft />}
                        color="#6f42c1"
                    />
                </div>

            </div>

            {/* Single general-purpose AI chatbot information */}

            <div className="sq-card p-3 mb-4">

                <div className="d-flex align-items-center gap-3">

                    <div className="text-primary fs-2">
                        <FaRobot />
                    </div>

                    <div>
                        <h5 className="mb-1">
                            SmartQueueBank AI Assistant
                        </h5>

                        <p className="text-secondary small mb-0">
                            Ask questions about your tokens, queue,
                            banking services, application support,
                            or anything else.
                        </p>
                    </div>

                </div>

            </div>

            {/* Active tokens and notifications */}

            <div className="row g-4">

                <div className="col-lg-7">

                    <div className="sq-card p-3 h-100">

                        <h5>Active tokens</h5>

                        {active.length === 0 ? (

                            <div className="text-secondary py-3">
                                You have no active token.

                                <Link to="/customer/select-service">
                                    Get one now
                                </Link>.
                            </div>

                        ) : (

                            <div className="list-group list-group-flush">

                                {active.map(t => (

                                    <Link
                                        key={t.id}
                                        to={`/customer/my-token/${t.id}`}
                                        className="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
                                    >

                                        <div>
                                            <strong className="fs-5">
                                                {t.tokenNumber}
                                            </strong>

                                            <div className="small text-secondary">
                                                {t.serviceName} - {t.branchName}
                                            </div>
                                        </div>

                                        <div className="text-end">

                                            <StatusBadge status={t.status} />

                                            {t.status === "WAITING" && (
                                                <div className="small text-secondary mt-1">
                                                    Position {t.position} - ~{t.estimatedWaitMinutes} min
                                                </div>
                                            )}

                                            {t.status === "CALLED" && (
                                                <div className="small text-primary mt-1">
                                                    Go to {t.counterName}
                                                </div>
                                            )}

                                        </div>

                                    </Link>

                                ))}

                            </div>

                        )}

                    </div>
                </div>

                <div className="col-lg-5">

                    <div className="sq-card p-3 h-100">

                        <h5>Recent notifications</h5>

                        {notes.length === 0 ? (

                            <div className="text-secondary py-3">
                                No notifications yet.
                            </div>

                        ) : (

                            <ul
                                className="list-unstyled mb-0"
                                style={{
                                    maxHeight: 320,
                                    overflowY: "auto"
                                }}
                            >

                                {notes.slice(0, 8).map(n => (

                                    <li
                                        key={n.id}
                                        className="py-2 border-bottom"
                                    >

                                        <div className="small">
                                            {n.message}
                                        </div>

                                        <div
                                            className="text-secondary"
                                            style={{ fontSize: "0.75rem" }}
                                        >
                                            {new Date(n.createdAt).toLocaleString()}
                                        </div>

                                    </li>

                                ))}

                            </ul>

                        )}

                    </div>
                </div>

            </div>

            {/* One general-purpose chatbot */}

            <Chatbot onTokenChange={load} />

        </div>
    );
}

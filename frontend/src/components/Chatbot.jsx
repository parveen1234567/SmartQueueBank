import React, { useState, useRef, useEffect, useCallback } from "react";
import {
    FaBuildingColumns,
    FaComments,
    FaRotateRight,
    FaXmark
} from "react-icons/fa6";
import { branchApi, queueApi, serviceApi, tokenApi } from "../api";
import { sendAiMessage } from "../api/aiApi";
import { errorMessage } from "../api/axios";
import ChatMessage from "./ChatMessage";
import ChatInput from "./ChatInput";
import "./chatbot.css";

const formatTimestamp = (date = new Date()) =>
    date.toLocaleTimeString([], {
        hour: "numeric",
        minute: "2-digit",
        hour12: true
    }).toLowerCase();

let nextId = 1;
const uid = (prefix = "msg") => `${prefix}-${Date.now()}-${nextId++}`;

const MAIN_MENU_OPTIONS = [
    { id: "opt-generate", label: "Generate a Token", action: "START_GENERATE" },
    { id: "opt-track", label: "Track My Token", action: "TRACK_TOKEN" },
    { id: "opt-queue", label: "Check Queue Status", action: "CHECK_QUEUE" },
    { id: "opt-services", label: "Banking Services", action: "LIST_SERVICES" },
    { id: "opt-cancel", label: "Cancel My Token", action: "START_CANCEL" },
    { id: "opt-other", label: "Other Queries", action: "OTHER_QUERIES" }
];

const NAV_FOLLOWUP_OPTIONS = [
    { id: "nav-menu", label: "Back to Main Menu", action: "MAIN_MENU", variant: "secondary" },
    { id: "nav-restart", label: "Restart Conversation", action: "RESTART", variant: "secondary" }
];

const buildWelcomeMessages = () => {
    const time = formatTimestamp();
    return [
        {
            id: uid("ai"),
            sender: "ai",
            text: "Hey! Welcome to SmartQueueBank. I'm your AI Banking Queue Assistant.",
            timestamp: time
        },
        {
            id: uid("ai"),
            sender: "ai",
            text: "I can help you generate tokens, track your queue, check waiting times, and answer questions about our banking services.",
            timestamp: time
        },
        {
            id: uid("ai"),
            sender: "ai",
            text: "What can I help you with today?",
            timestamp: time,
            options: MAIN_MENU_OPTIONS
        }
    ];
};

const formatTokenDetails = (token) => {
    const details = [
        { label: "Token Number", value: token.tokenNumber },
        { label: "Branch", value: token.branchName },
        { label: "Service", value: token.serviceName },
        { label: "Status", value: token.status }
    ];

    if (token.status === "WAITING") {
        details.push(
            { label: "Queue Position", value: `#${token.position}` },
            { label: "People Ahead", value: String(token.peopleAhead) },
            { label: "Estimated Wait", value: `~${token.estimatedWaitMinutes} min` }
        );
    } else if (token.status === "CALLED") {
        details.push(
            { label: "People Ahead", value: "0 (Your turn)" },
            {
                label: "Counter",
                value: token.counterName
                    ? `Proceed to ${token.counterName}`
                    : "Proceed to your counter"
            }
        );
    } else if (token.status === "SERVING") {
        details.push(
            { label: "People Ahead", value: "0" },
            {
                label: "Counter",
                value: token.counterName
                    ? `Serving at ${token.counterName}`
                    : "Service in progress"
            }
        );
    }

    if (token.nowServing) {
        details.push({ label: "Now Serving", value: token.nowServing });
    }

    return details;
};

const formatQueueDetails = (snapshot) => {
    const servingTokens = snapshot.nowServing?.length
        ? snapshot.nowServing
              .map((s) =>
                  s.counterName ? `${s.tokenNumber} (${s.counterName})` : s.tokenNumber
              )
              .join(", ")
        : "No token currently being served";

    const activeCounters = snapshot.nowServing?.length
        ? snapshot.nowServing
              .map((s) => s.counterName)
              .filter(Boolean)
              .join(", ") || "Active counter assigned"
        : "No counter currently serving";

    const estWait =
        snapshot.waitingCount === 0
            ? "0 min (No wait)"
            : `~${snapshot.waitingCount * snapshot.avgServiceMinutes} min (approx., ${snapshot.avgServiceMinutes} min/customer)`;

    const details = [
        { label: "Branch", value: snapshot.branchName },
        { label: "Service", value: `${snapshot.serviceName} (${snapshot.serviceCode})` },
        { label: "Currently Serving", value: servingTokens },
        { label: "Waiting Customers", value: String(snapshot.waitingCount) },
        { label: "Counters Serving", value: activeCounters },
        { label: "Est. Waiting Time", value: estWait }
    ];

    if (snapshot.nextTokens?.length) {
        details.push({
            label: "Next in Queue",
            value: snapshot.nextTokens.slice(0, 5).join(", ")
        });
    }

    return details;
};

const Chatbot = ({ onTokenChange }) => {
    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState(buildWelcomeMessages);
    const [loading, setLoading] = useState(false);

    const messagesEndRef = useRef(null);
    const inputRef = useRef(null);
    const requestInFlightRef = useRef(false);

    useEffect(() => {
        if (isOpen) {
            messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
        }
    }, [messages, loading, isOpen]);

    const appendMessages = useCallback((...newMsgs) => {
        setMessages((prev) => [...prev, ...newMsgs]);
    }, []);

    const makeAiMessage = (text, extra = {}) => ({
        id: uid("ai"),
        sender: "ai",
        text,
        timestamp: formatTimestamp(),
        ...extra
    });

    const makeUserMessage = (text) => ({
        id: uid("user"),
        sender: "user",
        text,
        timestamp: formatTimestamp()
    });

    const handleRestart = () => {
        if (requestInFlightRef.current) return;
        setMessages(buildWelcomeMessages());
    };

    const showMainMenu = () => {
        appendMessages(
            makeAiMessage("Sure! What else can I help you with today?", {
                options: MAIN_MENU_OPTIONS
            })
        );
    };

    const runAsync = async (fn) => {
        if (requestInFlightRef.current) return;
        requestInFlightRef.current = true;
        setLoading(true);
        try {
            await fn();
        } catch (err) {
            appendMessages(
                makeAiMessage(
                    errorMessage(err) || "Sorry, something went wrong. Please try again.",
                    {
                        isError: true,
                        options: NAV_FOLLOWUP_OPTIONS
                    }
                )
            );
        } finally {
            requestInFlightRef.current = false;
            setLoading(false);
        }
    };

    const handleOptionClick = async (option) => {
        if (requestInFlightRef.current || loading) return;

        if (option.action === "RESTART") {
            handleRestart();
            return;
        }

        appendMessages(makeUserMessage(option.label));

        switch (option.action) {
            case "MAIN_MENU":
                showMainMenu();
                break;

            case "START_GENERATE":
                appendMessages(makeAiMessage("Sure! Let's generate a token for you."));
                await runAsync(async () => {
                    const branches = await branchApi.list();
                    if (!branches.length) {
                        appendMessages(
                            makeAiMessage("No active bank branches are available right now.", {
                                options: NAV_FOLLOWUP_OPTIONS
                            })
                        );
                        return;
                    }
                    appendMessages(
                        makeAiMessage("Please select your branch:", {
                            options: [
                                ...branches.map((b) => ({
                                    id: `gen-br-${b.id}`,
                                    label: b.name,
                                    sublabel: [b.address, b.city].filter(Boolean).join(", "),
                                    action: "GEN_PICK_BRANCH",
                                    payload: b
                                })),
                                {
                                    id: "gen-cancel-menu",
                                    label: "Back to Main Menu",
                                    action: "MAIN_MENU",
                                    variant: "secondary"
                                }
                            ]
                        })
                    );
                });
                break;

            case "GEN_PICK_BRANCH": {
                const branch = option.payload;
                await runAsync(async () => {
                    const services = await serviceApi.list();
                    if (!services.length) {
                        appendMessages(
                            makeAiMessage("No active banking services are available right now.", {
                                options: NAV_FOLLOWUP_OPTIONS
                            })
                        );
                        return;
                    }
                    appendMessages(
                        makeAiMessage(
                            `Selected ${branch.name}. Now choose the banking service you need:`,
                            {
                                options: [
                                    ...services.map((s) => ({
                                        id: `gen-svc-${s.id}`,
                                        label: `${s.name} (${s.code})`,
                                        sublabel: `Avg. service time: ~${s.avgServiceMinutes} min`,
                                        action: "GEN_PICK_SERVICE",
                                        payload: { branch, service: s }
                                    })),
                                    {
                                        id: "gen-svc-menu",
                                        label: "Back to Main Menu",
                                        action: "MAIN_MENU",
                                        variant: "secondary"
                                    }
                                ]
                            }
                        )
                    );
                });
                break;
            }

            case "GEN_PICK_SERVICE": {
                const { branch, service } = option.payload;
                await runAsync(async () => {
                    const snapshot = await queueApi.forService(service.id, branch.id);
                    const nowServing = snapshot.nowServing?.length
                        ? snapshot.nowServing.map((s) => s.tokenNumber).join(", ")
                        : "No one yet";

                    appendMessages(
                        makeAiMessage("Please review and confirm your token details:", {
                            details: [
                                {
                                    label: "Branch",
                                    value: [branch.name, branch.city].filter(Boolean).join(", ")
                                },
                                {
                                    label: "Service",
                                    value: `${service.name} (${service.code})`
                                },
                                {
                                    label: "Waiting Ahead",
                                    value: `${snapshot.waitingCount} customer(s)`
                                },
                                { label: "Now Serving", value: nowServing },
                                {
                                    label: "Avg. Service Time",
                                    value: `${service.avgServiceMinutes} min`
                                }
                            ],
                            options: [
                                {
                                    id: `gen-confirm-${branch.id}-${service.id}`,
                                    label: "Confirm & Generate Token",
                                    action: "GEN_CONFIRM",
                                    payload: { branch, service }
                                },
                                {
                                    id: `gen-change-svc-${branch.id}`,
                                    label: "Choose Another Service",
                                    action: "GEN_PICK_BRANCH",
                                    payload: branch,
                                    variant: "secondary"
                                },
                                {
                                    id: "gen-confirm-menu",
                                    label: "Back to Main Menu",
                                    action: "MAIN_MENU",
                                    variant: "secondary"
                                }
                            ]
                        })
                    );
                });
                break;
            }

            case "GEN_CONFIRM": {
                const { branch, service } = option.payload;
                await runAsync(async () => {
                    const token = await tokenApi.generate({
                        branchId: branch.id,
                        serviceId: service.id
                    });
                    onTokenChange?.();
                    appendMessages(
                        makeAiMessage(
                            `Your token ${token.tokenNumber} has been generated!`,
                            {
                                details: formatTokenDetails(token),
                                options: [
                                    {
                                        id: "after-gen-track",
                                        label: "Track My Token",
                                        action: "TRACK_TOKEN"
                                    },
                                    {
                                        id: "after-gen-queue",
                                        label: "Check Queue Status",
                                        action: "CHECK_QUEUE"
                                    },
                                    ...NAV_FOLLOWUP_OPTIONS
                                ]
                            }
                        )
                    );
                });
                break;
            }

            case "TRACK_TOKEN":
                appendMessages(makeAiMessage("Sure! I can help you track your token."));
                await runAsync(async () => {
                    const activeTokens = await tokenApi.myActive();
                    if (!activeTokens.length) {
                        appendMessages(
                            makeAiMessage(
                                "You do not have any active tokens right now. Would you like to generate a new token or check your past tokens?",
                                {
                                    options: [
                                        {
                                            id: "track-none-gen",
                                            label: "Generate a Token",
                                            action: "START_GENERATE"
                                        },
                                        {
                                            id: "track-none-hist",
                                            label: "View Recent Token History",
                                            action: "VIEW_HISTORY"
                                        },
                                        ...NAV_FOLLOWUP_OPTIONS
                                    ]
                                }
                            )
                        );
                        return;
                    }

                    const tokenMessages = activeTokens.map((token, idx) =>
                        makeAiMessage(
                            activeTokens.length > 1
                                ? `Active Token ${idx + 1} of ${activeTokens.length}:`
                                : `Here are the live details for your active token:`,
                            {
                                details: formatTokenDetails(token),
                                options:
                                    idx === activeTokens.length - 1
                                        ? [
                                              {
                                                  id: "after-track-queue",
                                                  label: "Check Queue Status",
                                                  action: "CHECK_QUEUE"
                                              },
                                              {
                                                  id: "after-track-cancel",
                                                  label: "Cancel My Token",
                                                  action: "START_CANCEL"
                                              },
                                              ...NAV_FOLLOWUP_OPTIONS
                                          ]
                                        : undefined
                            }
                        )
                    );
                    appendMessages(...tokenMessages);
                });
                break;

            case "VIEW_HISTORY":
                await runAsync(async () => {
                    const history = await tokenApi.my();
                    if (!history.length) {
                        appendMessages(
                            makeAiMessage("You have not generated any tokens yet.", {
                                options: [
                                    {
                                        id: "hist-gen",
                                        label: "Generate a Token",
                                        action: "START_GENERATE"
                                    },
                                    ...NAV_FOLLOWUP_OPTIONS
                                ]
                            })
                        );
                        return;
                    }

                    const recent = history.slice(0, 5);
                    appendMessages(
                        makeAiMessage(`Here are your most recent ${recent.length} token(s):`, {
                            details: recent.map((t) => ({
                                label: `${t.tokenNumber} (${t.serviceCode})`,
                                value: `${t.status} • ${t.branchName}`
                            })),
                            options: [
                                {
                                    id: "hist-gen-more",
                                    label: "Generate a Token",
                                    action: "START_GENERATE"
                                },
                                ...NAV_FOLLOWUP_OPTIONS
                            ]
                        })
                    );
                });
                break;

            case "CHECK_QUEUE":
                appendMessages(makeAiMessage("Let me check the current queue status for you."));
                await runAsync(async () => {
                    const branches = await branchApi.list();
                    if (!branches.length) {
                        appendMessages(
                            makeAiMessage("No active bank branches found.", {
                                options: NAV_FOLLOWUP_OPTIONS
                            })
                        );
                        return;
                    }

                    if (branches.length === 1) {
                        const branch = branches[0];
                        const snapshots = await queueApi.forBranch(branch.id);
                        appendMessages(
                            makeAiMessage(
                                `Select a service at ${branch.name} to view live queue details:`,
                                {
                                    options: [
                                        ...snapshots.map((q) => ({
                                            id: `q-svc-${q.serviceId}`,
                                            label: `${q.serviceName} (${q.serviceCode})`,
                                            sublabel: `${q.waitingCount} waiting • ${
                                                q.nowServing?.length
                                                    ? `Serving: ${q.nowServing.map((s) => s.tokenNumber).join(", ")}`
                                                    : "No token serving"
                                            }`,
                                            action: "QUEUE_SHOW_SERVICE",
                                            payload: q
                                        })),
                                        {
                                            id: `q-all-${branch.id}`,
                                            label: "View All Services Overview",
                                            action: "QUEUE_SHOW_ALL",
                                            payload: { branch, snapshots }
                                        },
                                        {
                                            id: "q-menu",
                                            label: "Back to Main Menu",
                                            action: "MAIN_MENU",
                                            variant: "secondary"
                                        }
                                    ]
                                }
                            )
                        );
                        return;
                    }

                    appendMessages(
                        makeAiMessage("Please select a branch to check its live queues:", {
                            options: [
                                ...branches.map((b) => ({
                                    id: `q-br-${b.id}`,
                                    label: b.name,
                                    sublabel: [b.address, b.city].filter(Boolean).join(", "),
                                    action: "QUEUE_PICK_BRANCH",
                                    payload: b
                                })),
                                {
                                    id: "q-br-menu",
                                    label: "Back to Main Menu",
                                    action: "MAIN_MENU",
                                    variant: "secondary"
                                }
                            ]
                        })
                    );
                });
                break;

            case "QUEUE_PICK_BRANCH": {
                const branch = option.payload;
                await runAsync(async () => {
                    const snapshots = await queueApi.forBranch(branch.id);
                    appendMessages(
                        makeAiMessage(
                            `Select a service at ${branch.name} to view live queue details:`,
                            {
                                options: [
                                    ...snapshots.map((q) => ({
                                        id: `q-svc-${q.serviceId}`,
                                        label: `${q.serviceName} (${q.serviceCode})`,
                                        sublabel: `${q.waitingCount} waiting • ${
                                            q.nowServing?.length
                                                ? `Serving: ${q.nowServing.map((s) => s.tokenNumber).join(", ")}`
                                                : "No token serving"
                                        }`,
                                        action: "QUEUE_SHOW_SERVICE",
                                        payload: q
                                    })),
                                    {
                                        id: `q-all-${branch.id}`,
                                        label: "View All Services Overview",
                                        action: "QUEUE_SHOW_ALL",
                                        payload: { branch, snapshots }
                                    },
                                    {
                                        id: "q-svc-menu",
                                        label: "Back to Main Menu",
                                        action: "MAIN_MENU",
                                        variant: "secondary"
                                    }
                                ]
                            }
                        )
                    );
                });
                break;
            }

            case "QUEUE_SHOW_SERVICE": {
                const q = option.payload;
                appendMessages(
                    makeAiMessage(`Here is the live queue status for ${q.serviceName}:`, {
                        details: formatQueueDetails(q),
                        options: [
                            {
                                id: "q-another",
                                label: "Check Another Service Queue",
                                action: "CHECK_QUEUE"
                            },
                            {
                                id: "q-gen",
                                label: "Generate a Token",
                                action: "START_GENERATE"
                            },
                            ...NAV_FOLLOWUP_OPTIONS
                        ]
                    })
                );
                break;
            }

            case "QUEUE_SHOW_ALL": {
                const { branch, snapshots } = option.payload;
                appendMessages(
                    makeAiMessage(`Live queue overview for ${branch.name}:`, {
                        details: snapshots.map((q) => ({
                            label: `${q.serviceName} (${q.serviceCode})`,
                            value: `${q.waitingCount} waiting • ${
                                q.nowServing?.length
                                    ? `Serving ${q.nowServing.map((s) => s.tokenNumber).join(", ")}`
                                    : "Idle"
                            }`
                        })),
                        options: [
                            {
                                id: "q-all-gen",
                                label: "Generate a Token",
                                action: "START_GENERATE"
                            },
                            ...NAV_FOLLOWUP_OPTIONS
                        ]
                    })
                );
                break;
            }

            case "LIST_SERVICES":
                await runAsync(async () => {
                    const services = await serviceApi.list();
                    if (!services.length) {
                        appendMessages(
                            makeAiMessage("No banking services are currently active.", {
                                options: NAV_FOLLOWUP_OPTIONS
                            })
                        );
                        return;
                    }
                    appendMessages(
                        makeAiMessage(
                            "Here are the banking services available through SmartQueueBank:",
                            {
                                details: services.map((s) => ({
                                    label: `${s.name} (${s.code})`,
                                    value: `${s.description || "Banking counter service"} • ~${s.avgServiceMinutes} min`
                                })),
                                options: [
                                    {
                                        id: "svc-gen",
                                        label: "Generate a Token",
                                        action: "START_GENERATE"
                                    },
                                    {
                                        id: "svc-queue",
                                        label: "Check Queue Status",
                                        action: "CHECK_QUEUE"
                                    },
                                    ...NAV_FOLLOWUP_OPTIONS
                                ]
                            }
                        )
                    );
                });
                break;

            case "START_CANCEL":
                appendMessages(makeAiMessage("I can help you cancel your active token."));
                await runAsync(async () => {
                    const active = await tokenApi.myActive();
                    if (!active.length) {
                        appendMessages(
                            makeAiMessage("You do not have any active tokens to cancel right now.", {
                                options: [
                                    {
                                        id: "cancel-none-gen",
                                        label: "Generate a Token",
                                        action: "START_GENERATE"
                                    },
                                    ...NAV_FOLLOWUP_OPTIONS
                                ]
                            })
                        );
                        return;
                    }

                    const cancellable = active.filter(
                        (t) => t.status === "WAITING" || t.status === "CALLED"
                    );

                    if (!cancellable.length) {
                        appendMessages(
                            makeAiMessage(
                                `Your active token (${active[0].tokenNumber}) is currently ${active[0].status} and cannot be cancelled.`,
                                {
                                    options: [
                                        {
                                            id: "cancel-serving-track",
                                            label: "Track My Token",
                                            action: "TRACK_TOKEN"
                                        },
                                        ...NAV_FOLLOWUP_OPTIONS
                                    ]
                                }
                            )
                        );
                        return;
                    }

                    if (cancellable.length === 1) {
                        const target = cancellable[0];
                        appendMessages(
                            makeAiMessage("Are you sure you want to cancel this token?", {
                                details: [
                                    { label: "Token Number", value: target.tokenNumber },
                                    { label: "Branch", value: target.branchName },
                                    { label: "Service", value: target.serviceName },
                                    { label: "Status", value: target.status }
                                ],
                                options: [
                                    {
                                        id: `cancel-yes-${target.id}`,
                                        label: "Yes, Cancel Token",
                                        action: "CONFIRM_CANCEL",
                                        payload: target,
                                        variant: "danger"
                                    },
                                    {
                                        id: `cancel-no-${target.id}`,
                                        label: "No, Keep My Token",
                                        action: "ABORT_CANCEL",
                                        payload: target,
                                        variant: "secondary"
                                    }
                                ]
                            })
                        );
                        return;
                    }

                    appendMessages(
                        makeAiMessage("You have multiple active tokens. Which token would you like to cancel?", {
                            options: [
                                ...cancellable.map((t) => ({
                                    id: `cancel-pick-${t.id}`,
                                    label: `${t.tokenNumber} — ${t.serviceName}`,
                                    sublabel: `${t.branchName} • Status: ${t.status}`,
                                    action: "PICK_CANCEL_TOKEN",
                                    payload: t
                                })),
                                {
                                    id: "cancel-pick-menu",
                                    label: "Back to Main Menu",
                                    action: "MAIN_MENU",
                                    variant: "secondary"
                                }
                            ]
                        })
                    );
                });
                break;

            case "PICK_CANCEL_TOKEN": {
                const target = option.payload;
                appendMessages(
                    makeAiMessage("Are you sure you want to cancel this token?", {
                        details: [
                            { label: "Token Number", value: target.tokenNumber },
                            { label: "Branch", value: target.branchName },
                            { label: "Service", value: target.serviceName },
                            { label: "Status", value: target.status }
                        ],
                        options: [
                            {
                                id: `cancel-yes-${target.id}`,
                                label: "Yes, Cancel Token",
                                action: "CONFIRM_CANCEL",
                                payload: target,
                                variant: "danger"
                            },
                            {
                                id: `cancel-no-${target.id}`,
                                label: "No, Keep My Token",
                                action: "ABORT_CANCEL",
                                payload: target,
                                variant: "secondary"
                            }
                        ]
                    })
                );
                break;
            }

            case "CONFIRM_CANCEL": {
                const target = option.payload;
                await runAsync(async () => {
                    const cancelled = await tokenApi.cancel(target.id);
                    onTokenChange?.();
                    appendMessages(
                        makeAiMessage(
                            `Token ${cancelled.tokenNumber} (${cancelled.serviceName}) has been cancelled.`,
                            {
                                options: [
                                    {
                                        id: "after-cancel-gen",
                                        label: "Generate a Token",
                                        action: "START_GENERATE"
                                    },
                                    ...NAV_FOLLOWUP_OPTIONS
                                ]
                            }
                        )
                    );
                });
                break;
            }

            case "ABORT_CANCEL": {
                const target = option.payload;
                appendMessages(
                    makeAiMessage(`Okay, your token ${target.tokenNumber} remains active.`, {
                        options: [
                            {
                                id: "abort-track",
                                label: "Track My Token",
                                action: "TRACK_TOKEN"
                            },
                            ...NAV_FOLLOWUP_OPTIONS
                        ]
                    })
                );
                break;
            }

            case "OTHER_QUERIES":
                appendMessages(
                    makeAiMessage("Sure! Please tell me what you would like to know.", {
                        options: NAV_FOLLOWUP_OPTIONS
                    })
                );
                setTimeout(() => inputRef.current?.focus(), 60);
                break;

            default:
                showMainMenu();
                break;
        }
    };

    const handleSendMessage = async (message) => {
        if (requestInFlightRef.current || loading) return;

        appendMessages(makeUserMessage(message));

        await runAsync(async () => {
            const reply = await sendAiMessage(message);
            appendMessages(
                makeAiMessage(reply, {
                    options: NAV_FOLLOWUP_OPTIONS
                })
            );
        });
    };

    const latestOptionsMessageId = [...messages]
        .reverse()
        .find((m) => Array.isArray(m.options) && m.options.length > 0)?.id;

    return (
        <div className="smartqueue-chatbot">
            {!isOpen && (
                <button
                    type="button"
                    className="sq-chatbot-toggle"
                    onClick={() => setIsOpen(true)}
                    aria-label="Open SmartQueueBank AI support assistant"
                    title="SmartQueueBank Support Assistant"
                >
                    <FaComments aria-hidden="true" />
                    <span className="sq-toggle-label">Support</span>
                </button>
            )}

            {isOpen && (
                <section
                    className="sq-chatbot-window"
                    aria-label="SmartQueueBank Support Assistant"
                >
                    <header className="sq-chatbot-header">
                        <div className="sq-header-brand">
                            <span className="sq-header-icon" aria-hidden="true">
                                <FaBuildingColumns />
                            </span>
                            <div>
                                <h3>SmartQueueBank Support</h3>
                                <span>AI Banking Queue Assistant</span>
                            </div>
                        </div>

                        <div className="sq-header-actions">
                            <button
                                type="button"
                                className="sq-header-btn"
                                onClick={handleRestart}
                                disabled={loading}
                                aria-label="Restart conversation"
                                title="Restart conversation"
                            >
                                <FaRotateRight aria-hidden="true" />
                            </button>
                            <button
                                type="button"
                                className="sq-header-btn"
                                onClick={() => setIsOpen(false)}
                                aria-label="Close chatbot"
                                title="Close"
                            >
                                <FaXmark aria-hidden="true" />
                            </button>
                        </div>
                    </header>

                    <div className="sq-chatbot-messages">
                        <div className="sq-date-pill-wrap">
                            <span className="sq-date-pill">Today</span>
                        </div>

                        <p className="sq-chat-disclaimer">
                            Please excuse any mistakes as we work to better answer your
                            questions. Do not share PINs, OTPs, or bank passwords.
                        </p>

                        {messages.map((message) => (
                            <ChatMessage
                                key={message.id}
                                message={message}
                                isLatestOptions={message.id === latestOptionsMessageId}
                                onOptionClick={handleOptionClick}
                                disabled={loading}
                            />
                        ))}

                        {loading && (
                            <div className="sq-chat-turn ai">
                                <div
                                    className="sq-chat-bubble ai sq-typing-bubble"
                                    aria-live="polite"
                                >
                                    <span className="sq-dot" />
                                    <span className="sq-dot" />
                                    <span className="sq-dot" />
                                    <span className="sq-typing-text">
                                        Assistant is checking...
                                    </span>
                                </div>
                            </div>
                        )}

                        <div ref={messagesEndRef} />
                    </div>

                    <ChatInput
                        onSend={handleSendMessage}
                        disabled={loading}
                        inputRef={inputRef}
                    />
                </section>
            )}
        </div>
    );
};

export default Chatbot;

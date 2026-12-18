import { Client } from '@stomp/stompjs';

const WS_URL = import.meta.env.VITE_WS_URL || 'ws://localhost:8080/ws';

/**
 * Opens a STOMP connection (authenticated with the JWT) and subscribes to the given topics.
 *
 * topics: [{ destination: '/topic/queue/1/2', handler: (payload) => {} }]
 * Returns a function that closes the connection - call it from a useEffect cleanup.
 * The client reconnects automatically every 5 seconds if the connection drops.
 */
export function connectSocket({ token, topics, onStatus }) {
  const client = new Client({
    brokerURL: WS_URL,
    connectHeaders: { Authorization: `Bearer ${token}` },
    reconnectDelay: 5000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    onConnect: () => {
      onStatus?.(true);
      topics.forEach(({ destination, handler }) => {
        client.subscribe(destination, (message) => {
          try {
            handler(JSON.parse(message.body));
          } catch (e) {
            console.error('Bad WebSocket message', e);
          }
        });
      });
    },
    onWebSocketClose: () => onStatus?.(false),
    onStompError: (frame) => console.error('STOMP error', frame.headers?.message),
  });
  client.activate();
  return () => client.deactivate();
}

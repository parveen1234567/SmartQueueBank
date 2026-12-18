import { useEffect, useRef, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { connectSocket } from './websocket';

/**
 * React hook around the STOMP service. Handlers can change on every render without reconnecting;
 * the connection is only re-created when the list of destinations changes.
 * Returns true while the socket is connected.
 */
export default function useSocket(topics, enabled = true) {
  const { token } = useAuth();
  const [connected, setConnected] = useState(false);
  const latest = useRef(topics);
  latest.current = topics;
  const key = topics.map((t) => t.destination).join('|');

  useEffect(() => {
    if (!token || !enabled || !key) return undefined;
    const wrapped = key.split('|').map((destination, index) => ({
      destination,
      handler: (payload) => latest.current[index]?.handler(payload),
    }));
    const close = connectSocket({ token, topics: wrapped, onStatus: setConnected });
    return () => {
      close();
      setConnected(false);
    };
  }, [token, key, enabled]);

  return connected;
}

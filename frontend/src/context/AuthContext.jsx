
import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState
} from 'react';

import { authApi } from '../api';
import { TOKEN_KEY } from '../api/axios';

const AuthContext = createContext(null);
const USER_KEY = 'sq_user';

function loadUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);

    return raw && localStorage.getItem(TOKEN_KEY)
      ? JSON.parse(raw)
      : null;

  } catch {
    return null;
  }
}

export const homePathFor = (role) =>
  role === 'ADMIN'
    ? '/admin'
    : role === 'STAFF'
      ? '/staff'
      : '/customer';

export function AuthProvider({ children }) {

  const [user, setUser] = useState(loadUser);

  const store = useCallback((auth) => {

    const profile = {
      userId: auth.userId,
      fullName: auth.fullName,
      email: auth.email,
      role: auth.role,
    };

    localStorage.setItem(TOKEN_KEY, auth.token);

    localStorage.setItem(
      USER_KEY,
      JSON.stringify(profile)
    );

    setUser(profile);

    return profile;

  }, []);

  // Send OTP
  const sendRegistrationOtp = useCallback(
    async (body) => {
      return await authApi.sendRegistrationOtp(body);
    },
    []
  );

  // Verify OTP and log in customer
  const verifyRegistrationOtp = useCallback(
    async (email, otp) => {

      const auth = await authApi.verifyRegistrationOtp({
        email,
        otp
      });

      return store(auth);
    },
    [store]
  );

  // Existing login
  const login = useCallback(
    async (email, password) => {

      const auth = await authApi.login({
        email,
        password
      });

      return store(auth);
    },
    [store]
  );

  const logout = useCallback(() => {

    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);

    setUser(null);

  }, []);

  const value = useMemo(
    () => ({
      user,
      token: localStorage.getItem(TOKEN_KEY),
      isAuthenticated: !!user,
      login,
      sendRegistrationOtp,
      verifyRegistrationOtp,
      logout
    }),
    [
      user,
      login,
      sendRegistrationOtp,
      verifyRegistrationOtp,
      logout
    ]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {

  const ctx = useContext(AuthContext);

  if (!ctx) {
    throw new Error(
      'useAuth must be used inside AuthProvider'
    );
  }

  return ctx;
}

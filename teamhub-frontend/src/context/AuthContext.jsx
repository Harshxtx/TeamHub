import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { authApi } from "../api/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem("teamhub_token"));
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("teamhub_user")) || null;
    } catch {
      return null;
    }
  });

  useEffect(() => {
    if (token) localStorage.setItem("teamhub_token", token);
    else localStorage.removeItem("teamhub_token");

    if (user) localStorage.setItem("teamhub_user", JSON.stringify(user));
    else localStorage.removeItem("teamhub_user");
  }, [token, user]);

  const login = async (email, password) => {
    const response = await authApi.login({ email, password });
    const data = response.data;
    const receivedToken = data.token || data.jwt || data.accessToken;
    if (!receivedToken) throw new Error("Login succeeded but no JWT token was returned.");

    setToken(receivedToken);
    setUser(data.user || data.userResponse || null);
    return data;
  };

  const logout = () => {
    setToken(null);
    setUser(null);
  };

  const value = useMemo(
    () => ({
      token,
      user,
      setUser,
      login,
      logout,
      isAuthenticated: Boolean(token),
    }),
    [token, user]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import ProtectedRoute from "./components/ProtectedRoute";
import AppLayout from "./components/AppLayout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Home from "./pages/Home";
import DiscoverTeams from "./pages/DiscoverTeams";
import TeamDetails from "./pages/TeamDetails";
import CreateTeam from "./pages/CreateTeam";
import MyTeam from "./pages/MyTeam";
import JoinRequests from "./pages/JoinRequests";
import Profile from "./pages/Profile";
import Messages from "./pages/Messages";
import UserProfile from "./pages/UserProfile";
import Admin from "./pages/Admin";

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route path="/" element={<Home />} />
            <Route path="/discover" element={<DiscoverTeams />} />
            <Route path="/teams/:teamId" element={<TeamDetails />} />
            <Route path="/create-team" element={<CreateTeam />} />
            <Route path="/my-team" element={<MyTeam />} />
            <Route path="/join-requests" element={<JoinRequests />} />
            <Route path="/messages" element={<Messages />} />
            <Route path="/profile" element={<Profile />} />
            <Route path="/users/:userId" element={<UserProfile />} />
            <Route path="/admin" element={<Admin />} />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthProvider>
  );
}
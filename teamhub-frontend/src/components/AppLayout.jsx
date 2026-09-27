import { NavLink, Outlet, useNavigate } from "react-router-dom";
import {
  Home as HomeIcon,
  Search,
  Users,
  PlusCircle,
  Inbox,
  MessageCircle,
  UserCircle,
  LogOut,
  Bell,
  ShieldCheck,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";

const links = [
  { to: "/", label: "Home", icon: HomeIcon },
  { to: "/discover", label: "Discover Teams", icon: Search },
  { to: "/my-team", label: "My Team", icon: Users },
  { to: "/create-team", label: "Create Team", icon: PlusCircle },
  { to: "/join-requests", label: "Join Requests", icon: Inbox },
  { to: "/messages", label: "Messages", icon: MessageCircle, progress: true },
  { to: "/profile", label: "Profile", icon: UserCircle },
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark"><Users size={21} /></div>
          <span>TeamHub</span>
        </div>

        <nav className="sidebar-nav">
          {user?.role === "ADMIN" && (
            <NavLink to="/admin" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <ShieldCheck size={18} />
              <span>Admin</span>
            </NavLink>
          )}
          {links.map(({ to, label, icon: Icon, progress }) => (
            <NavLink
              key={to}
              to={to}
              end={to === "/"}
              className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}
            >
              <Icon size={18} />
              <span>{label}</span>
              {progress && <span className="progress-pill">In progress</span>}
            </NavLink>
          ))}
        </nav>

        <button
          className="logout-button"
          onClick={() => {
            logout();
            navigate("/login");
          }}
        >
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-spacer" />
          <button className="icon-button" title="Notifications">
            <Bell size={19} />
          </button>
          <button className="profile-chip" onClick={() => navigate("/profile")}>
            <span className="avatar small">{(user?.name || "U").charAt(0).toUpperCase()}</span>
            <span>{user?.name || "Student"}</span>
          </button>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
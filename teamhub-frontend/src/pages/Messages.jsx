import { MessageCircle } from "lucide-react";
import PageHeader from "../components/PageHeader";

export default function Messages() {
  return (
    <>
      <PageHeader title="Messages" subtitle="Connect with your teammates and collaborators." />
      <div className="in-progress panel">
        <div className="in-progress-icon"><MessageCircle size={34} /></div>
        <h2>Messaging is in progress</h2>
        <p>This feature is currently in progress. We'll add real-time messaging later.</p>
      </div>
    </>
  );
}
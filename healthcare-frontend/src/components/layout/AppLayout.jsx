import { Outlet } from "react-router-dom";
import Sidebar from "./Sidebar";
import TopNavbar from "./TopNavbar";

export function AppLayout() {
  return (
    <div className="app-layout">
      <Sidebar />
      <div className="app-main-content">
        <TopNavbar />
        <main className="content-container">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default AppLayout;

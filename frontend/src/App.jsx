
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import ReceptionistDashboard from "./pages/ReceptionistDashboard";
import CreateClinic from "./pages/CreateClinic";
import PatientDashboard from "./pages/PatientDashboard";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route
                    path="/"
                    element={<Navigate to="/login" replace />}
                />

                <Route
                    path="/login"
                    element={<Login />}
                />

                <Route
                    path="/register"
                    element={<Register />}
                />

                <Route
                    path="/create-clinic"
                    element={<CreateClinic />}
                />

                <Route
                    path="/patient"
                    element={<PatientDashboard />}
                />

                <Route
                    path="/receptionist"
                    element={<ReceptionistDashboard />}
                />

                <Route
                    path="*"
                    element={<Navigate to="/login" replace />}
                />
            </Routes>
        </BrowserRouter>
    );
}

export default App;

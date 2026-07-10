import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute';
import PublicLayout from './layouts/PublicLayout';
import AdminLayout from './layouts/AdminLayout';
import Home from './pages/Home';
import Login from './pages/Login';
import Registracija from './pages/Registracija';
import NovaPrijava from './pages/NovaPrijava';
import PrijavaEditor from './pages/PrijavaEditor';
import MojePrijave from './pages/MojePrijave';
import Uplatnica from './pages/Uplatnica';
import AdminTermini from './pages/AdminTermini';
import AdminCenovnik from './pages/AdminCenovnik';
import AdminPrijave from './pages/AdminPrijave';
import SpisakPoTerminu from './pages/SpisakPoTerminu';
import AdminStatistics from './components/AdminStatistics';

export default function App() {
  return (
    <Routes>
      {/* Javne i kandidatske strane — gornja navigacija + podnožje */}
      <Route element={<PublicLayout />}>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/registracija" element={<Registracija />} />
        <Route
          path="/nova-prijava"
          element={
            <ProtectedRoute uloga="KANDIDAT">
              <NovaPrijava />
            </ProtectedRoute>
          }
        />
        <Route
          path="/prijava/:id"
          element={
            <ProtectedRoute uloga="KANDIDAT">
              <PrijavaEditor />
            </ProtectedRoute>
          }
        />
        <Route
          path="/moje-prijave"
          element={
            <ProtectedRoute uloga="KANDIDAT">
              <MojePrijave />
            </ProtectedRoute>
          }
        />
        <Route
          path="/uplatnica"
          element={
            <ProtectedRoute uloga="KANDIDAT">
              <Uplatnica />
            </ProtectedRoute>
          }
        />
      </Route>

      {/* Admin panel — bočna navigacija */}
      <Route
        element={
          <ProtectedRoute uloga="ADMINISTRATOR">
            <AdminLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/admin/statistika" element={<AdminStatistics />} />
        <Route path="/admin/termini" element={<AdminTermini />} />
        <Route path="/admin/cenovnik" element={<AdminCenovnik />} />
        <Route path="/admin/prijave" element={<AdminPrijave />} />
        <Route path="/admin/spisak" element={<SpisakPoTerminu />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

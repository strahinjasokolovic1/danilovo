import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// cuva rutu: bez logina -> /login; pogresna uloga -> pocetna
export default function ProtectedRoute({ uloga, children }) {
  const { korisnik } = useAuth();

  if (!korisnik) {
    return <Navigate to="/login" replace />;
  }
  if (uloga && korisnik.uloga !== uloga) {
    return <Navigate to="/" replace />;
  }
  return children;
}

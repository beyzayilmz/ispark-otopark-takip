import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { isLoggedIn } from '../utils/auth';

// Giriş yapılmadan açılmaması gereken sayfaları sarar.
// Giriş yoksa /giris'e yönlendirir ve gitmek istediği adresi state'te taşır.
export default function ProtectedRoute() {
    const location = useLocation();

    if (!isLoggedIn()) {
        return <Navigate to="/giris" replace state={{ from: location.pathname }} />;
    }
    return <Outlet />;
}
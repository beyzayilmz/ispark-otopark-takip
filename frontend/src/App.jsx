import { Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from './layouts/AppLayout';
import LoginPage from './pages/LoginPage';
import MapPage from './pages/MapPage';
import PlaceholderPage from './pages/PlaceholderPage';
import NotFoundPage from './pages/NotFoundPage';
import { isLoggedIn } from './utils/auth';
import ProtectedRoute from './components/ProtectedRoute';
import VehiclesPage from './pages/VehiclesPage';
import ReservationsPage from './pages/ReservationsPage';
import FavoritesPage from './pages/FavoritesPage';
import SubscriptionsPage from './pages/SubscriptionsPage';

//uygulama açılınca giriş yapılmışsa haritaya, yapılmamışsa giriş ekranına
function HomeRedirect(){
    return <Navigate to={isLoggedIn() ? '/harita' : '/giris'} replace />;
}

export default function App() {
    return (
        <Routes>
            <Route path="/" element={<HomeRedirect />} />

            {/* Giriş ekranı tam sayfa: üst menü yok */}
            <Route path="/giris" element={<LoginPage />} />

            <Route element={<AppLayout />}>
                {/* Herkese açık: girişsiz görülebilen tek sayfa */}
                <Route path="/harita" element={<MapPage />} />

                {/* Sadece giriş yapmış kullanıcılar */}
                <Route element={<ProtectedRoute />}>
                    <Route path="/rezervasyonlarim" element={<ReservationsPage />} />
                    <Route path="/araclarim" element={<VehiclesPage />} />
                    <Route path="/favorilerim" element={<FavoritesPage />} />
                    <Route path="/abonelik" element={<SubscriptionsPage />} />
                </Route>
            </Route>

            <Route path="*" element={<NotFoundPage />} />
        </Routes>
    );
}

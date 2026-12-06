import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getFavorites, removeFavorite } from '../api/client';
import ParkingLotCard from '../components/ParkingLotCard';
import { errorMessage } from '../utils/errors';
import './FavoritesPage.css';

export default function FavoritesPage() {
    const [lots, setLots] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        getFavorites()
            .then(setLots)
            .catch((err) => setError(errorMessage(err)))
            .finally(() => setLoading(false));
    }, []);

    // Bu sayfada kalbe basmak = favorilerden çıkarmak
    const handleRemove = async (lot) => {
        setError('');
        try {
            await removeFavorite(lot.id);
            setLots((list) => list.filter((l) => l.id !== lot.id));
        } catch (err) {
            setError(errorMessage(err));
        }
    };

    return (
        <section className="container">
            <p className="eyebrow">Hesabım</p>
            <h1 className="page-title">Favorilerim</h1>
            <p className="muted">Sık kullandığın otoparkların anlık doluluğu burada.</p>

            {error && <p className="form-error favorites-error" role="alert">{error}</p>}

            {loading ? (
                <p className="muted">Yükleniyor…</p>
            ) : lots.length === 0 ? (
                <div className="card favorites-empty">
                    <p>Henüz favori otoparkın yok.</p>
                    <p className="muted">Haritada bir otoparkın kalbine tıklayarak ekleyebilirsin.</p>
                    <Link to="/harita" className="btn btn-primary">Haritaya git</Link>
                </div>
            ) : (
                <ul className="favorites-grid">
                    {lots.map((lot) => (
                        <li key={lot.id}>
                            <ParkingLotCard lot={lot} isFavorite onToggleFavorite={handleRemove} />
                        </li>
                    ))}
                </ul>
            )}
        </section>
    );
}
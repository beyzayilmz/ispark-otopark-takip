import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cancelReservation, getReservations } from '../api/client';
import { errorMessage } from '../utils/errors';
import './ReservationsPage.css';

const STATUS = {
    ACTIVE: { label: 'Aktif', tone: 'active' },
    COMPLETED: { label: 'Tamamlandı', tone: 'done' },
    CANCELLED: { label: 'İptal edildi', tone: 'cancelled' },
};

const formatDate = (value) =>
    new Date(value).toLocaleString('tr-TR', { dateStyle: 'medium', timeStyle: 'short' });

const formatPrice = (value) =>
    value == null ? '–' : Number(value).toLocaleString('tr-TR', { style: 'currency', currency: 'TRY' });

export default function ReservationsPage() {
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        getReservations()
            .then(setReservations)
            .catch((err) => setError(errorMessage(err)))
            .finally(() => setLoading(false));
    }, []);

    const handleCancel = async (r) => {
        if (!window.confirm(`${r.parkingLotName} rezervasyonunu iptal etmek istiyor musun?`)) return;
        setError('');
        try {
            const updated = await cancelReservation(r.id);
            setReservations((list) => list.map((x) => (x.id === updated.id ? updated : x)));
        } catch (err) {
            setError(errorMessage(err));
        }
    };

    const active = reservations.filter((r) => r.status === 'ACTIVE');
    const past = reservations.filter((r) => r.status !== 'ACTIVE');

    const renderCard = (r) => {
        const status = STATUS[r.status] ?? { label: r.status, tone: 'done' };
        const canCancel = r.status === 'ACTIVE' && new Date(r.startTime) > new Date();

        return (
            <article key={r.id} className={`card reservation-card tone-${status.tone}`}>
                <div className="reservation-card__main">
                    <div className="reservation-card__head">
                        <h3>{r.parkingLotName}</h3>
                        <span className="reservation-badge">{status.label}</span>
                    </div>
                    <p className="muted">{r.district} · {r.vehiclePlate}</p>
                    <p className="reservation-card__time">
                        {formatDate(r.startTime)} → {formatDate(r.endTime)}
                    </p>
                </div>
                <div className="reservation-card__side">
                    <strong>{formatPrice(r.totalPrice)}</strong>
                    {canCancel && (
                        <button type="button" className="btn btn-danger" onClick={() => handleCancel(r)}>İptal et</button>
                    )}
                </div>
            </article>
        );
    };

    return (
        <section className="container">
            <p className="eyebrow">Hesabım</p>
            <h1 className="page-title">Rezervasyonlarım</h1>

            {error && <p className="form-error reservations-error" role="alert">{error}</p>}

            {loading ? (
                <p className="muted">Yükleniyor…</p>
            ) : reservations.length === 0 ? (
                <div className="card reservations-empty">
                    <p>Henüz rezervasyonun yok.</p>
                    <Link to="/harita" className="btn btn-primary">Haritadan otopark seç</Link>
                </div>
            ) : (
                <>
                    <h2 className="reservations-section">Aktif ({active.length})</h2>
                    {active.length === 0
                        ? <p className="muted">Aktif rezervasyonun yok.</p>
                        : <div className="reservations-list">{active.map(renderCard)}</div>}

                    {past.length > 0 && (
                        <>
                            <h2 className="reservations-section">Geçmiş</h2>
                            <div className="reservations-list">{past.map(renderCard)}</div>
                        </>
                    )}
                </>
            )}
        </section>
    );
}
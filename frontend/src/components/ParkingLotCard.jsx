import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { isLoggedIn } from '../utils/auth';
import ReservationModal from './ReservationModal';
import './ParkingLotCard.css';

// Boş yer oranına göre durum etiketi ve rengi
function statusOf(lot) {
    if (lot.open === false) return { label: 'Kapalı', tone: 'closed' };
    const ratio = lot.capacity > 0 ? lot.emptyCapacity / lot.capacity : 0;
    if (ratio >= 0.4) return { label: 'Müsait', tone: 'ok' };
    if (ratio >= 0.15) return { label: 'Az yer var', tone: 'warn' };
    return { label: 'Neredeyse dolu', tone: 'full' };
}

export default function ParkingLotCard({ lot }) {
    const navigate = useNavigate();
    const [reserving, setReserving] = useState(false);
    const status = statusOf(lot);
    const canReserve = lot.open !== false && lot.emptyCapacity > 0;

    // Giriş yoksa önce giriş ekranına; girişten sonra haritaya geri döner
    const handleReserve = () => {
        if (!isLoggedIn()) {
            navigate('/giris', { state: { from: '/harita' } });
            return;
        }
        setReserving(true);
    };

    return (
        <article className={`lot-card tone-${status.tone}`}>
            <header className="lot-card__head">
                <h3>{lot.name}</h3>
                <div className="lot-card__tags">
                    {lot.type && <span className="tag">{lot.type}</span>}
                    <span className="status"><span className="dot" aria-hidden="true" />{status.label}</span>
                </div>
            </header>

            <div className="lot-card__numbers">
                <span className="lot-card__empty">{lot.emptyCapacity?.toLocaleString('tr-TR') ?? '–'}</span>
                <span className="muted">boş yer / {lot.capacity?.toLocaleString('tr-TR') ?? '–'}</span>
            </div>

            <div className="lot-card__bar" role="img" aria-label={`Yüzde ${lot.occupancyPercent} dolu`}>
                <span style={{ width: `${lot.occupancyPercent}%` }} />
            </div>

            <dl className="lot-card__meta">
                <div><dt>Doluluk</dt><dd>%{lot.occupancyPercent}</dd></div>
                <div><dt>Çalışma saatleri</dt><dd>{lot.workHours || '–'}</dd></div>
                <div><dt>Ücretsiz süre</dt><dd>{lot.freeTime ? `${lot.freeTime} dk` : 'Yok'}</dd></div>
            </dl>

            <button type="button" className="btn btn-primary lot-card__reserve"
                    disabled={!canReserve} onClick={handleReserve}>
                {canReserve ? 'Rezervasyon yap' : 'Şu an rezervasyon yapılamaz'}
            </button>

            {reserving && <ReservationModal lot={lot} onClose={() => setReserving(false)} />}
        </article>
    );
}
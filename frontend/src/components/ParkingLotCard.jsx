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

// Google Haritalar yol tarifi linki. origin verilmediği için kullanıcının o anki konumu kullanılır.
function directionsUrl(lot) {
    if (lot.latitude == null || lot.longitude == null) return null;
    return `https://www.google.com/maps/dir/?api=1&destination=${lot.latitude},${lot.longitude}&travelmode=driving`;
}

export default function ParkingLotCard({ lot, isFavorite = false, onToggleFavorite }) {
    const navigate = useNavigate();
    const [reserving, setReserving] = useState(false);
    const status = statusOf(lot);
    const canReserve = lot.open !== false && lot.emptyCapacity > 0;
    const directions = directionsUrl(lot);

    // Giriş yoksa önce giriş ekranına; girişten sonra haritaya geri döner
    const handleReserve = () => {
        if (!isLoggedIn()) {
            navigate('/giris', { state: { from: '/harita' } });
            return;
        }
        setReserving(true);
    };

    const handleFavorite = () => {
        if (!isLoggedIn()) {
            navigate('/giris', { state: { from: '/harita' } });
            return;
        }
        onToggleFavorite(lot);
    };

    return (
        <article className={`lot-card tone-${status.tone}`}>
            {onToggleFavorite && (
                <button
                    type="button"
                    className={'lot-card__fav' + (isFavorite ? ' is-active' : '')}
                    aria-pressed={isFavorite}
                    aria-label={isFavorite ? 'Favorilerden çıkar' : 'Favorilere ekle'}
                    title={isFavorite ? 'Favorilerden çıkar' : 'Favorilere ekle'}
                    onClick={handleFavorite}
                >
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M12 21s-7.5-4.6-9.5-9.2C1.2 8.6 3.2 5 6.6 5c2 0 3.4 1.1 4.4 2.5C12 6.1 13.4 5 15.4 5c3.4 0 5.4 3.6 4.1 6.8C19.5 16.4 12 21 12 21z" />
                    </svg>
                </button>
            )}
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

            <div className="lot-card__actions">
                <button type="button" className="btn btn-primary lot-card__reserve"
                        disabled={!canReserve} onClick={handleReserve}>
                    {canReserve ? 'Rezervasyon yap' : 'Şu an rezervasyon yapılamaz'}
                </button>
                {directions && (
                    <a href={directions} target="_blank" rel="noopener noreferrer"
                       className="btn btn-outline lot-card__directions" aria-label={`${lot.name} için yol tarifi`}>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                             strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                            <path d="M3 11l18-8-8 18-2-8-8-2z" />
                        </svg>
                        Yol tarifi
                    </a>
                )}
            </div>

            {reserving && <ReservationModal lot={lot} onClose={() => setReserving(false)} />}
        </article>
    );
}
import { useEffect, useMemo, useState } from 'react';
import { createPortal } from 'react-dom';
import { Link } from 'react-router-dom';
import { createReservation, getVehicles } from '../api/client';
import { errorMessage } from '../utils/errors';
import './ReservationModal.css';

// Backend'deki app.reservation.hourly-rate ile aynı. Sadece ön izleme; asıl fiyatı backend hesaplar.
const HOURLY_RATE = 40;

// Date -> <input type="datetime-local"> değeri: "2026-12-04T15:00"
function toInputValue(date) {
    const pad = (n) => String(n).padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

// Varsayılan başlangıç: bir sonraki tam saat
function nextFullHour(addHours = 0) {
    const d = new Date();
    d.setMinutes(0, 0, 0);
    d.setHours(d.getHours() + 1 + addHours);
    return d;
}

const formatPrice = (value) =>
    Number(value).toLocaleString('tr-TR', { style: 'currency', currency: 'TRY' });

export default function ReservationModal({ lot, onClose }) {
    const [vehicles, setVehicles] = useState([]);
    const [loadingVehicles, setLoadingVehicles] = useState(true);
    const [vehicleId, setVehicleId] = useState('');
    const [start, setStart] = useState(() => toInputValue(nextFullHour()));
    const [end, setEnd] = useState(() => toInputValue(nextFullHour(2)));
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);
    const [created, setCreated] = useState(null);   // başarılıysa oluşan rezervasyon

    // Kullanıcının araçlarını getir, ilkini seçili yap
    useEffect(() => {
        getVehicles()
            .then((list) => {
                setVehicles(list);
                if (list.length > 0) setVehicleId(String(list[0].id));
            })
            .catch((err) => setError(errorMessage(err)))
            .finally(() => setLoadingVehicles(false));
    }, []);

    // Esc ile kapat
    useEffect(() => {
        const onKey = (e) => { if (e.key === 'Escape') onClose(); };
        document.addEventListener('keydown', onKey);
        return () => document.removeEventListener('keydown', onKey);
    }, [onClose]);

    // Tahmini ücret: başlayan her saat
    const estimate = useMemo(() => {
        const minutes = (new Date(end) - new Date(start)) / 60000;
        if (!(minutes > 0)) return null;
        return Math.ceil(minutes / 60) * HOURLY_RATE;
    }, [start, end]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSaving(true);
        try {
            const reservation = await createReservation({
                parkingLotId: lot.id,
                vehicleId: Number(vehicleId),
                startTime: start,
                endTime: end,
            });
            setCreated(reservation);
        } catch (err) {
            setError(errorMessage(err));
        } finally {
            setSaving(false);
        }
    };

    // Arka plana tıklanınca kapat (pencerenin içine tıklanınca değil)
    const handleOverlay = (e) => {
        if (e.target === e.currentTarget) onClose();
    };

    return createPortal(
        <div className="modal-overlay" onMouseDown={handleOverlay}>
            <div className="modal" role="dialog" aria-modal="true" aria-labelledby="reserve-title">
                <button type="button" className="modal__close" aria-label="Kapat" onClick={onClose}>×</button>

                <p className="eyebrow">Rezervasyon</p>
                <h2 id="reserve-title">{lot.name}</h2>
                <p className="muted modal__sub">
                    {lot.district} · {lot.emptyCapacity?.toLocaleString('tr-TR')} boş yer
                </p>

                {created ? (
                    <div className="modal__success">
                        <p><strong>Rezervasyonun oluşturuldu.</strong></p>
                        <p className="muted">
                            {created.vehiclePlate} · Toplam {formatPrice(created.totalPrice)}
                        </p>
                        <div className="modal__actions">
                            <Link to="/rezervasyonlarim" className="btn btn-primary">Rezervasyonlarıma git</Link>
                            <button type="button" className="btn btn-outline" onClick={onClose}>Kapat</button>
                        </div>
                    </div>
                ) : loadingVehicles ? (
                    <p className="muted">Yükleniyor…</p>
                ) : vehicles.length === 0 ? (
                    <div className="modal__success">
                        <p>Rezervasyon için önce bir araç eklemelisin.</p>
                        <div className="modal__actions">
                            <Link to="/araclarim" className="btn btn-primary">Araç ekle</Link>
                        </div>
                    </div>
                ) : (
                    <form className="modal__form" onSubmit={handleSubmit}>
                        <label>
                            Araç
                            <select value={vehicleId} onChange={(e) => setVehicleId(e.target.value)} required>
                                {vehicles.map((v) => (
                                    <option key={v.id} value={v.id}>
                                        {v.plate}{v.brand ? ` · ${v.brand} ${v.model ?? ''}` : ''}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <div className="modal__row">
                            <label>
                                Başlangıç
                                <input type="datetime-local" value={start} min={toInputValue(new Date())}
                                       onChange={(e) => setStart(e.target.value)} required />
                            </label>
                            <label>
                                Bitiş
                                <input type="datetime-local" value={end} min={start}
                                       onChange={(e) => setEnd(e.target.value)} required />
                            </label>
                        </div>

                        <div className="modal__price">
                            <span className="muted">Tahmini ücret ({HOURLY_RATE} ₺ / saat)</span>
                            <strong>{estimate !== null ? formatPrice(estimate) : '–'}</strong>
                        </div>

                        {error && <p className="form-error" role="alert">{error}</p>}

                        <div className="modal__actions">
                            <button type="submit" className="btn btn-primary" disabled={saving}>
                                {saving ? 'Kaydediliyor…' : 'Rezervasyonu onayla'}
                            </button>
                            <button type="button" className="btn btn-outline" onClick={onClose}>Vazgeç</button>
                        </div>
                    </form>
                )}
            </div>
        </div>,
        document.body,
    );
}
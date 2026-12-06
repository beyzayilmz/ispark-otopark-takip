import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
    cancelSubscription, createSubscription, getDistricts,
    getParkingLots, getPlans, getSubscriptions, getVehicles,
} from '../api/client';
import { errorMessage } from '../utils/errors';
import './SubscriptionsPage.css';

const STATUS = {
    ACTIVE: { label: 'Aktif', tone: 'active' },
    EXPIRED: { label: 'Süresi doldu', tone: 'done' },
    CANCELLED: { label: 'İptal edildi', tone: 'cancelled' },
};

const formatDate = (value) =>
    new Date(value).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' });

const formatPrice = (value) =>
    Number(value).toLocaleString('tr-TR', { style: 'currency', currency: 'TRY' });

export default function SubscriptionsPage() {
    const [subscriptions, setSubscriptions] = useState([]);
    const [plans, setPlans] = useState([]);
    const [vehicles, setVehicles] = useState([]);
    const [districts, setDistricts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    // Satın alma formu
    const [planId, setPlanId] = useState(null);
    const [vehicleId, setVehicleId] = useState('');
    const [district, setDistrict] = useState('');
    const [lots, setLots] = useState([]);
    const [lotId, setLotId] = useState('');
    const [saving, setSaving] = useState(false);
    const [formError, setFormError] = useState('');
    const [success, setSuccess] = useState('');

    // Sayfa açılınca gereken her şeyi paralel çek
    useEffect(() => {
        Promise.all([getSubscriptions(), getPlans(), getVehicles(), getDistricts()])
            .then(([subs, planList, vehicleList, districtList]) => {
                setSubscriptions(subs);
                setPlans(planList);
                setVehicles(vehicleList);
                if (vehicleList.length > 0) setVehicleId(String(vehicleList[0].id));
                setDistricts([...districtList].sort((a, b) => a.name.localeCompare(b.name, 'tr')));
            })
            .catch((err) => setError(errorMessage(err)))
            .finally(() => setLoading(false));
    }, []);

    // İlçe değişince o ilçenin otoparklarını getir
    useEffect(() => {
        setLots([]);
        setLotId('');
        if (!district) return;
        let cancelled = false;
        getParkingLots({ district })
            .then((data) => {
                if (cancelled) return;
                setLots(data);
                if (data.length > 0) setLotId(String(data[0].id));
            })
            .catch((err) => { if (!cancelled) setFormError(errorMessage(err)); });
        return () => { cancelled = true; };
    }, [district]);

    const selectedPlan = useMemo(() => plans.find((p) => p.id === planId), [plans, planId]);

    const choosePlan = (id) => {
        setPlanId(id);
        setFormError('');
        setSuccess('');
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setFormError('');
        setSuccess('');
        setSaving(true);
        try {
            const created = await createSubscription({
                planId,
                vehicleId: Number(vehicleId),
                parkingLotId: Number(lotId),
            });
            setSubscriptions((list) => [created, ...list]);
            setSuccess(`${created.planName} aboneliğin ${formatDate(created.endDate)} tarihine kadar aktif.`);
            setPlanId(null);
            setDistrict('');
        } catch (err) {
            setFormError(errorMessage(err));
        } finally {
            setSaving(false);
        }
    };

    const handleCancel = async (s) => {
        if (!window.confirm(`${s.vehiclePlate} için ${s.planName} aboneliğini iptal etmek istiyor musun?`)) return;
        setError('');
        try {
            const updated = await cancelSubscription(s.id);
            setSubscriptions((list) => list.map((x) => (x.id === updated.id ? updated : x)));
        } catch (err) {
            setError(errorMessage(err));
        }
    };

    if (loading) {
        return <section className="container"><p className="muted">Yükleniyor…</p></section>;
    }

    return (
        <section className="container">
            <p className="eyebrow">Hesabım</p>
            <h1 className="page-title">Abonelik</h1>

            {error && <p className="form-error sub-gap" role="alert">{error}</p>}
            {success && <p className="sub-success sub-gap" role="status">{success}</p>}

            {/* --- Aboneliklerim --- */}
            <h2 className="sub-section">Aboneliklerim</h2>
            {subscriptions.length === 0 ? (
                <p className="muted">Henüz aboneliğin yok. Aşağıdan bir paket seçebilirsin.</p>
            ) : (
                <div className="sub-list">
                    {subscriptions.map((s) => {
                        const status = STATUS[s.status] ?? { label: s.status, tone: 'done' };
                        return (
                            <article key={s.id} className={`card sub-card tone-${status.tone}`}>
                                <div>
                                    <div className="sub-card__head">
                                        <h3>{s.planName}</h3>
                                        <span className="sub-badge">{status.label}</span>
                                    </div>
                                    <p className="muted">{s.vehiclePlate} · {s.parkingLotName} ({s.district})</p>
                                    <p className="sub-card__dates">{formatDate(s.startDate)} → {formatDate(s.endDate)}</p>
                                </div>
                                <div className="sub-card__side">
                                    <strong>{formatPrice(s.price)}</strong>
                                    {s.status === 'ACTIVE' && (
                                        <button type="button" className="btn btn-danger" onClick={() => handleCancel(s)}>İptal et</button>
                                    )}
                                </div>
                            </article>
                        );
                    })}
                </div>
            )}

            {/* --- Paketler --- */}
            <h2 className="sub-section">Yeni abonelik</h2>
            {plans.length === 0 ? (
                <p className="muted">Şu anda satın alınabilir paket yok.</p>
            ) : (
                <div className="plan-grid">
                    {plans.map((p) => (
                        <button
                            key={p.id}
                            type="button"
                            className={'card plan-card' + (p.id === planId ? ' is-selected' : '')}
                            aria-pressed={p.id === planId}
                            onClick={() => choosePlan(p.id)}
                        >
                            <span className="plan-card__name">{p.name}</span>
                            <span className="plan-card__price">{formatPrice(p.price)}</span>
                            <span className="muted">{p.durationDays} gün</span>
                            {p.description && <span className="plan-card__desc">{p.description}</span>}
                        </button>
                    ))}
                </div>
            )}

            {/* --- Satın alma formu: paket seçilince açılır --- */}
            {selectedPlan && (
                vehicles.length === 0 ? (
                    <div className="card sub-form">
                        <p>Abonelik için önce bir araç eklemelisin.</p>
                        <Link to="/araclarim" className="btn btn-primary">Araç ekle</Link>
                    </div>
                ) : (
                    <form className="card sub-form" onSubmit={handleSubmit}>
                        <h3>{selectedPlan.name} · {formatPrice(selectedPlan.price)}</h3>

                        <label>
                            Araç
                            <select value={vehicleId} onChange={(e) => setVehicleId(e.target.value)} required>
                                {vehicles.map((v) => <option key={v.id} value={v.id}>{v.plate}</option>)}
                            </select>
                        </label>

                        <label>
                            İlçe
                            <select value={district} onChange={(e) => setDistrict(e.target.value)} required>
                                <option value="">İlçe seç</option>
                                {districts.map((d) => <option key={d.id} value={d.name}>{d.name}</option>)}
                            </select>
                        </label>

                        <label>
                            Otopark
                            <select value={lotId} onChange={(e) => setLotId(e.target.value)} required disabled={!district}>
                                {!district && <option value="">Önce ilçe seç</option>}
                                {lots.map((l) => <option key={l.id} value={l.id}>{l.name}</option>)}
                            </select>
                        </label>

                        {formError && <p className="form-error" role="alert">{formError}</p>}

                        <div className="sub-form__actions">
                            <button type="submit" className="btn btn-primary" disabled={saving || !lotId}>
                                {saving ? 'Kaydediliyor…' : 'Aboneliği başlat'}
                            </button>
                            <button type="button" className="btn btn-outline" onClick={() => setPlanId(null)}>Vazgeç</button>
                        </div>
                    </form>
                )
            )}
        </section>
    );
}
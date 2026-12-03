import { useEffect, useState } from 'react';
import { createVehicle, deleteVehicle, getVehicles, updateVehicle } from '../api/client';
import './VehiclesPage.css';

const EMPTY_FORM = { plate: '', brand: '', model: '', color: '' };

// Backend'in hata cevabından okunur bir mesaj çıkar
function errorMessage(err) {
    const data = err.response?.data;
    if (data?.errors) return Object.values(data.errors)[0];   // @Valid alan hataları
    return data?.message || 'Sunucuya ulaşılamadı, tekrar dene.';
}

export default function VehiclesPage() {
    const [vehicles, setVehicles] = useState([]);
    const [loading, setLoading] = useState(true);
    const [listError, setListError] = useState('');

    const [form, setForm] = useState(EMPTY_FORM);
    const [editingId, setEditingId] = useState(null);   // null = yeni araç, sayı = düzenlenen araç
    const [saving, setSaving] = useState(false);
    const [formError, setFormError] = useState('');

    // Sayfa açılınca araçları getir (READ)
    useEffect(() => {
        getVehicles()
            .then(setVehicles)
            .catch((err) => setListError(errorMessage(err)))
            .finally(() => setLoading(false));
    }, []);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const resetForm = () => {
        setForm(EMPTY_FORM);
        setEditingId(null);
        setFormError('');
    };

    const startEdit = (vehicle) => {
        setEditingId(vehicle.id);
        setForm({
            plate: vehicle.plate,
            brand: vehicle.brand || '',
            model: vehicle.model || '',
            color: vehicle.color || '',
        });
        setFormError('');
    };

    // CREATE veya UPDATE
    const handleSubmit = async (e) => {
        e.preventDefault();
        setFormError('');
        setSaving(true);
        try {
            if (editingId) {
                const updated = await updateVehicle(editingId, form);
                setVehicles((list) => list.map((v) => (v.id === updated.id ? updated : v)));
            } else {
                const created = await createVehicle(form);
                setVehicles((list) => [created, ...list]);
            }
            resetForm();
        } catch (err) {
            setFormError(errorMessage(err));
        } finally {
            setSaving(false);
        }
    };

    // DELETE
    const handleDelete = async (vehicle) => {
        if (!window.confirm(`${vehicle.plate} plakalı aracı silmek istiyor musun?`)) return;
        setListError('');
        try {
            await deleteVehicle(vehicle.id);
            setVehicles((list) => list.filter((v) => v.id !== vehicle.id));
            if (editingId === vehicle.id) resetForm();
        } catch (err) {
            setListError(errorMessage(err));
        }
    };

    return (
        <section className="container">
            <p className="eyebrow">Hesabım</p>
            <h1 className="page-title">Araçlarım</h1>
            <p className="muted">Rezervasyon ve abonelikte kullanacağın araçları buradan yönet.</p>

            <div className="vehicles-layout">
                {/* FORM */}
                <form className="card vehicle-form" onSubmit={handleSubmit}>
                    <h2>{editingId ? 'Aracı düzenle' : 'Yeni araç ekle'}</h2>

                    <label>
                        Plaka *
                        <input name="plate" value={form.plate} onChange={handleChange}
                               placeholder="34 ABC 123" required maxLength={15} />
                    </label>
                    <label>
                        Marka
                        <input name="brand" value={form.brand} onChange={handleChange}
                               placeholder="Örn. Renault" maxLength={50} />
                    </label>
                    <label>
                        Model
                        <input name="model" value={form.model} onChange={handleChange}
                               placeholder="Örn. Clio" maxLength={50} />
                    </label>
                    <label>
                        Renk
                        <input name="color" value={form.color} onChange={handleChange}
                               placeholder="Örn. Beyaz" maxLength={30} />
                    </label>

                    {formError && <p className="form-error" role="alert">{formError}</p>}

                    <div className="vehicle-form__actions">
                        <button type="submit" className="btn btn-primary" disabled={saving}>
                            {saving ? 'Kaydediliyor…' : editingId ? 'Kaydet' : 'Ekle'}
                        </button>
                        {editingId && (
                            <button type="button" className="btn btn-outline" onClick={resetForm}>Vazgeç</button>
                        )}
                    </div>
                </form>

                {/* LİSTE */}
                <div className="vehicle-list">
                    {listError && <p className="form-error" role="alert">{listError}</p>}

                    {loading ? (
                        <p className="muted">Yükleniyor…</p>
                    ) : vehicles.length === 0 ? (
                        <div className="card vehicle-empty">
                            <p>Henüz kayıtlı aracın yok.</p>
                            <p className="muted">Soldaki formdan ilk aracını ekle.</p>
                        </div>
                    ) : (
                        vehicles.map((v) => (
                            <article key={v.id} className={'card vehicle-card' + (editingId === v.id ? ' is-editing' : '')}>
                                <div>
                                    <span className="vehicle-card__plate">{v.plate}</span>
                                    <p className="vehicle-card__info">
                                        {[v.brand, v.model, v.color].filter(Boolean).join(' · ') || 'Bilgi girilmemiş'}
                                    </p>
                                </div>
                                <div className="vehicle-card__actions">
                                    <button type="button" className="btn btn-outline" onClick={() => startEdit(v)}>Düzenle</button>
                                    <button type="button" className="btn btn-danger" onClick={() => handleDelete(v)}>Sil</button>
                                </div>
                            </article>
                        ))
                    )}
                </div>
            </div>
        </section>
    );
}
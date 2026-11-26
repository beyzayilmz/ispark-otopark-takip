import { useEffect, useState } from 'react';
import Logo from '../components/Logo';
import { login, register } from '../api/client';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { isLoggedIn, saveAuth } from '../utils/auth';
import bogaz from '../assets/login/bogaz.jpg';
import ortakoy from '../assets/login/ortakoy.jpg';
import tarihiYarimada from '../assets/login/tarihi-yarimada.jpg';
import halic from '../assets/login/halic.jpg';
import suleymaniye from '../assets/login/suleymaniye.jpg';
import './LoginPage.css';

const SLIDES = [
    { src: bogaz, caption: 'Boğaz Köprüsü ve Levent silüeti' },
    { src: ortakoy, caption: 'Ortaköy Camii ve Boğaz' },
    { src: tarihiYarimada, caption: 'Kemerin ardından Tarihi Yarımada' },
    { src: halic, caption: 'Haliç ağzında gün batımı' },
    { src: suleymaniye, caption: 'Süleymaniye Camii ve Galata Kulesi' },
];

const TEXT = {
    login: {
        headline: 'Tekrar\nhoş geldin.',
        subline: 'Rezervasyonlarına, araçlarına ve favori otoparklarına ulaşmak için giriş yap.',
    },
    register: {
        headline: 'Hesabın\nyok mu?',
        subline: 'İstanbul’un 39 ilçesindeki otoparkları gör, boş yeri bul, yerini önceden ayır. Kayıt ücretsiz.',
    },
};

const EMPTY_FORM = { fullName: '', email: '', phone: '', password: '' };

// --- Küçük ikonlar ---
const IconMail = () => (
    <svg className="auth-field__icon" viewBox="0 0 24 24" aria-hidden="true">
        <rect x="3" y="5" width="18" height="14" rx="2" /><path d="M3 7l9 6 9-6" />
    </svg>
);
const IconLock = () => (
    <svg className="auth-field__icon" viewBox="0 0 24 24" aria-hidden="true">
        <rect x="5" y="11" width="14" height="10" rx="2" /><path d="M8 11V8a4 4 0 0 1 8 0v3" />
    </svg>
);
const IconUser = () => (
    <svg className="auth-field__icon" viewBox="0 0 24 24" aria-hidden="true">
        <circle cx="12" cy="8" r="4" /><path d="M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6" />
    </svg>
);
const IconPhone = () => (
    <svg className="auth-field__icon" viewBox="0 0 24 24" aria-hidden="true">
        <rect x="7" y="3" width="10" height="18" rx="2" /><path d="M11 17h2" />
    </svg>
);

export default function LoginPage() {
    const navigate = useNavigate();
    const location = useLocation();
    //korumalı bir sayfadan yönlendirildiyse girişten sonra oraya dön
    const redirectTo = location.state?.from || '/harita';

    const [mode, setMode] = useState('login');      // 'login' | 'register'
    const [slide, setSlide] = useState(0);          // arka plandaki görsel
    const [form, setForm] = useState(EMPTY_FORM);
    const [remember, setRemember] = useState(false);
    const [kvkk, setKvkk] = useState(false);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const isLogin = mode === 'login';

    // 5 saniyede bir görsel değiştir. Sayfadan çıkınca timer'ı durdur (cleanup).
    useEffect(() => {
        const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        if (reduce) return;
        const timer = setInterval(() => {
            setSlide((i) => (i + 1) % SLIDES.length);
        }, 5000);
        return () => clearInterval(timer);
    }, []);

    // Tüm inputlar için tek handler: input'un name'i form'daki alanla aynı
    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const switchMode = (next) => {
        setMode(next);
        setError('');
    };

    const handleSubmit = async (e) => {
        e.preventDefault();          // sayfanın yenilenmesini engelle
        setError('');

        if (!isLogin && !kvkk) {
            setError('Devam etmek için koşulları kabul etmelisin.');
            return;
        }

        setLoading(true);
        try {
            if (!isLogin) {
                // Backend kayıttan sonra token dönmüyor; kayıt başarılıysa hemen giriş yapıyoruz
                await register({
                    fullName: form.fullName,
                    email: form.email,
                    password: form.password,
                    phone: form.phone || null,
                });
            }
            const auth = await login(form.email, form.password);
            saveAuth(auth, remember);
            navigate(redirectTo, { replace: true });
        } catch (err) {
            setError(err.response?.data?.message || 'Sunucuya ulaşılamadı, tekrar dene.');
        } finally {
            setLoading(false);
        }
    };

    if (isLoggedIn()) {
        return <Navigate to="/harita" replace />;
    }

    return (
        <div className="login-page">
            {/* Arka plan görselleri: hepsi üst üste, sadece aktif olan görünür */}
            {SLIDES.map((s, i) => (
                <img
                    key={s.src}
                    src={s.src}
                    alt=""
                    aria-hidden="true"
                    className={'login-bg' + (i === slide ? ' is-active' : '')}
                />
            ))}
            <div className="login-overlay" aria-hidden="true" />

            <div className="login-layout">
                {/* SOL: logo, başlık, slayt noktaları */}
                <section className="login-hero">
                    <Logo />

                    <div className="login-hero__text">
                        <h1>{TEXT[mode].headline}</h1>
                        <p>{TEXT[mode].subline}</p>
                        <Link to="/harita" className="login-hero__link">Giriş yapmadan haritaya bak →</Link>
                    </div>

                    <div className="login-dots">
                        <div role="group" aria-label="Arka plan görseli" className="login-dots__group">
                            {SLIDES.map((s, i) => (
                                <button
                                    key={s.src}
                                    type="button"
                                    onClick={() => setSlide(i)}
                                    aria-label={`${i + 1}. görsel: ${s.caption}`}
                                    aria-pressed={i === slide}
                                    className="login-dot"
                                >
                                    <span className={i === slide ? 'is-active' : ''} />
                                </button>
                            ))}
                        </div>
                        <span className="login-dots__caption">{SLIDES[slide].caption}</span>
                    </div>
                </section>

                {/* SAĞ: buzlu cam panel ve form */}
                <section className="login-panel" aria-label={isLogin ? 'Giriş formu' : 'Kayıt formu'}>
                    <div className="login-panel__inner">
                        <h2>{isLogin ? 'Giriş yap' : 'Kayıt ol'}</h2>

                        <form onSubmit={handleSubmit} className="auth-form">
                            {!isLogin && (
                                <div className="auth-field">
                                    <label htmlFor="fullName" className="sr-only">Ad soyad</label>
                                    <input id="fullName" name="fullName" type="text" placeholder="Ad soyad"
                                           autoComplete="name" required maxLength={100}
                                           value={form.fullName} onChange={handleChange} />
                                    <IconUser />
                                </div>
                            )}

                            <div className="auth-field">
                                <label htmlFor="email" className="sr-only">E-posta</label>
                                <input id="email" name="email" type="email" placeholder="E-posta"
                                       autoComplete="email" required
                                       value={form.email} onChange={handleChange} />
                                <IconMail />
                            </div>

                            {!isLogin && (
                                <div className="auth-field">
                                    <label htmlFor="phone" className="sr-only">Telefon, isteğe bağlı</label>
                                    <input id="phone" name="phone" type="tel" placeholder="Telefon (isteğe bağlı)"
                                           autoComplete="tel" maxLength={20}
                                           value={form.phone} onChange={handleChange} />
                                    <IconPhone />
                                </div>
                            )}

                            <div className="auth-field">
                                <label htmlFor="password" className="sr-only">Şifre</label>
                                <input id="password" name="password" type="password"
                                       placeholder={isLogin ? 'Şifre' : 'Şifre (en az 8 karakter)'}
                                       autoComplete={isLogin ? 'current-password' : 'new-password'}
                                       required minLength={isLogin ? undefined : 8}
                                       value={form.password} onChange={handleChange} />
                                <IconLock />
                            </div>

                            {isLogin ? (
                                <div className="auth-row">
                                    <label className="auth-check">
                                        <input type="checkbox" checked={remember}
                                               onChange={(e) => setRemember(e.target.checked)} />
                                        Beni hatırla
                                    </label>
                                </div>
                            ) : (
                                <label className="auth-check auth-check--top">
                                    <input type="checkbox" checked={kvkk}
                                           onChange={(e) => setKvkk(e.target.checked)} />
                                    <span>
                    <strong>Kullanım koşullarını</strong> ve <strong>KVKK aydınlatma metnini</strong> kabul ediyorum.
                  </span>
                                </label>
                            )}

                            {error && <p className="auth-error" role="alert">{error}</p>}

                            <div className="auth-actions">
                                <button type="submit" className="auth-submit" disabled={loading}>
                                    {loading ? 'Bekle…' : isLogin ? 'Giriş yap' : 'Kayıt ol'}
                                    <span aria-hidden="true">›</span>
                                </button>
                                <button type="button" className="auth-switch"
                                        onClick={() => switchMode(isLogin ? 'register' : 'login')}>
                                    {isLogin ? 'Hesabın yok mu?' : 'Zaten hesabın var mı?'}
                                </button>
                            </div>
                        </form>
                    </div>
                </section>
            </div>
        </div>
    );
}
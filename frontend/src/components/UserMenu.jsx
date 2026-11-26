import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { clearAuth, getUser } from '../utils/auth';
import './UserMenu.css';

export default function UserMenu() {
    const navigate = useNavigate();
    const user = getUser();
    const [open, setOpen] = useState(false);
    const menuRef = useRef(null);

    // Menü açıkken dışarı tıklanırsa ya da Esc'ye basılırsa kapat
    useEffect(() => {
        if (!open) return;

        const handleClick = (e) => {
            if (menuRef.current && !menuRef.current.contains(e.target)) setOpen(false);
        };
        const handleKey = (e) => {
            if (e.key === 'Escape') setOpen(false);
        };

        document.addEventListener('mousedown', handleClick);
        document.addEventListener('keydown', handleKey);
        return () => {
            document.removeEventListener('mousedown', handleClick);
            document.removeEventListener('keydown', handleKey);
        };
    }, [open]);

    const handleLogout = () => {
        clearAuth();
        navigate('/giris', { replace: true });
    };

    return (
        <div className="user-menu" ref={menuRef}>
            <button
                type="button"
                className="user-menu__trigger"
                aria-label="Hesap menüsü"
                aria-expanded={open}
                onClick={() => setOpen(!open)}
            >
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <circle cx="12" cy="8" r="4" />
                    <path d="M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6" />
                </svg>
            </button>

            {open && (
                <div className="user-menu__dropdown" role="menu">
                    <div className="user-menu__info">
                        <strong>{user?.fullName}</strong>
                        <span>{user?.email}</span>
                    </div>
                    <button type="button" role="menuitem" className="user-menu__logout" onClick={handleLogout}>
                        Çıkış yap
                    </button>
                </div>
            )}
        </div>
    );
}
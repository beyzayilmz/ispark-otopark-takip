const TOKEN_KEY = 'token';
const USER_KEY = 'user';

//girişten sonra token ve kullanıcıyı sakla
export function saveAuth( {token, user}, remember) {
    clearAuth();
    const storage = remember ? localStorage : sessionStorage;
    storage.setItem(TOKEN_KEY, token);
    storage.setItem(USER_KEY, JSON.stringify(user));
}

export function getToken() {
    return localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY);
}

export function getUser(){
    const raw = localStorage.getItem(USER_KEY) || sessionStorage.getItem(TOKEN_KEY);
    return raw ? JSON.parse(raw) : null;
}

export function isLoggedIn() {
    return getToken() !== null;
}

//çıkışta ikisini de temizle
export function clearAuth() {
    [localStorage, sessionStorage].forEach((s) => {
        s.removeItem(TOKEN_KEY);
        s.removeItem(USER_KEY);
    });
}
import logo from '../assets/copycontrollogo.png';
import '../styles/main.css';
import '../styles/login.css';

import {protocol} from'../config.ts';
import {host} from'../config.ts';
import {port} from'../config.ts';

export function render(): string {
    return `
    <div class="login-page">
        <div class="login-card">
            <div class="login-logo">
                <img src="${logo}" alt="Logo" />
            </div>
    
            <div id="message" class="message hidden"></div>
    
            <form id="loginForm" class="login-form">
                <h5 class="login-title">Sign in to our platform</h5>
    
                <div class="form-group">
                    <label for="username">Username</label>
                    <input type="text" name="username" id="username" required />
                </div>
    
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" name="password" id="password" required />
                </div>
    
                <button type="submit" class="btn-login">Login</button>
            </form>
        </div>
    </div>
    `;
}

export async function initLoginForm(): Promise<void> {
    const form = document.getElementById("loginForm") as HTMLFormElement;
    const messageDiv = document.getElementById("message") as HTMLDivElement;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();

        const username = (document.getElementById("username") as HTMLInputElement).value;
        const password = (document.getElementById("password") as HTMLInputElement).value;


        try {
            const response = await fetch(`${protocol}://${host}:${port}/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ username, password }),
                credentials: "include"
            });

            console.log("Odpověď ze serveru:", response.status, response.statusText);

            if (response.ok) {
                console.log("Přihlášení úspěšné, přesměrování na /home");
                window.location.href = "/home";
            } else {
                console.warn("Neúspěšné přihlášení");
                messageDiv.textContent = "Špatné přihlašovací údaje.";
                messageDiv.classList.remove("hidden");
            }

        } catch (error) {
            console.error("Chyba při připojení k backendu:", error);
            messageDiv.textContent = "Chyba při připojení k serveru.";
            messageDiv.classList.remove("hidden");
        }
    });
}


import logo from '../assets/copycontrollogo.png';
import '../styles/output.css';

import {protocol} from'../config.ts';
import {host} from'../config.ts';
import {port} from'../config.ts';

export function render(): string {
    return `
<div class="h-screen flex justify-center items-center bg-gray-100">

    <div class="w-full max-w-sm p-4 bg-white border border-gray-200 rounded-lg shadow sm:p-6 md:p-8 dark:bg-gray-800 dark:border-gray-700">
        <div class="flex justify-center mb-6">
            <img src=="${logo}" alt="Logo" class="h-16">
        </div>

        <div id="message" class="hidden text-red-600 mb-4 text-sm text-center font-semibold"></div>

        <form id="loginForm" class="space-y-6">
            <h5 class="text-xl font-medium text-gray-900 dark:text-white">Sign in to our platform</h5>
            <div>
                <label for="username" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">Username</label>
                <input type="text" name="username" id="username" class="input" required />
            </div>
            <div>
                <label for="password" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">Password</label>
                <input type="password" name="password" id="password" class="input" required />
            </div>
            <button type="submit" class="btn-primary">Login</button>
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


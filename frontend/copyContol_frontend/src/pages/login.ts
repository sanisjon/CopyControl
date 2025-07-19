import logo from '../assets/copycontrollogo.png';
import '../styles/main.css';
import '../styles/login.css';

import {protocol} from'../config.ts';
import {host} from'../config.ts';
import {port} from'../config.ts';

/**
 * Renders the login page with form inputs for username and password.
 *
 * @returns {string} HTML string of the login page.
 */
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

/**
 * Initializes login form submission:
 * - Submits login credentials to backend.
 * - Redirects to home on success.
 * - Displays error message on failure.
 *
 * @returns {Promise<void>}
 */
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

            if (response.ok) {
                window.location.href = "/home";
            } else {
                messageDiv.textContent = "Wrong login data.";
                messageDiv.classList.remove("hidden");
            }

        } catch (error) {
            alert("Server connection error: "+error)
            messageDiv.textContent = "Connection error.";
            messageDiv.classList.remove("hidden");
        }
    });
}


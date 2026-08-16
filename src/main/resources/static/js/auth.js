document.addEventListener('DOMContentLoaded', () => {

    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        const errorMessage = document.getElementById('errorMessage');

        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;
            errorMessage.textContent = '';

            try {
                const response = await fetch(`${BASE_URL}/auth/login`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email, password })
                });

                if (response.ok) {
                    const data = await response.json();
                    localStorage.setItem('jwt_token', data.token);

                    const payload = JSON.parse(atob(data.token.split('.')[1]));
                    const role = payload.role;

                    if (role === 'ADMIN') {
                        window.location.href = 'admin-dashboard.html';
                    } else if (role === 'ENGINEER') {
                        window.location.href = 'engineer-dashboard.html';
                    } else {
                        window.location.href = 'dashboard.html';
                    }
                } else {
                    errorMessage.textContent = 'Invalid email or password.';
                }
            } catch (error) {
                errorMessage.textContent = 'Unable to connect to the server.';
            }
        });
    }

    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        const regErrorMessage = document.getElementById('regErrorMessage');
        const regSuccessMessage = document.getElementById('regSuccessMessage');

        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const firstName = document.getElementById('firstName').value;
            const lastName = document.getElementById('lastName').value;
            const email = document.getElementById('regEmail').value;
            const password = document.getElementById('regPassword').value;

            regErrorMessage.textContent = '';
            regSuccessMessage.textContent = '';

            try {
                const response = await fetch(`${BASE_URL}/auth/register`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ firstName, lastName, email, password })
                });

                if (response.ok) {
                    regSuccessMessage.textContent = 'Registration successful! Redirecting to login...';
                    registerForm.reset();
                    setTimeout(() => {
                        window.location.href = 'index.html';
                    }, 2000);
                } else {
                    const errorText = await response.text();
                    let errorMsg = 'Registration failed. Email might already be in use.';
                    try {
                        const errObj = JSON.parse(errorText);
                        if (errObj && errObj.message) {
                            errorMsg = errObj.message;
                        }
                    } catch (e) {
                        if (errorText) errorMsg = errorText;
                    }
                    regErrorMessage.textContent = errorMsg;
                }
            } catch (error) {
                regErrorMessage.textContent = 'Unable to connect to the server.';
            }
        });
    }
});
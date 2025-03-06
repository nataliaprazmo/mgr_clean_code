function login(event) {
    event.preventDefault();
    
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    fetch('/api/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ username, password })
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Login failed');
        }
        const token = response.headers.get('Authorization');
        if (token) {
            localStorage.setItem('jwt_token', token);
        }
        return response.json();
    })
    .then(data => {
        if (data.token) {
            localStorage.setItem('jwt_token', 'Bearer ' + data.token);
            window.location.href = '/';
        } else {
            throw new Error('No token received');
        }
    })
    .catch(error => {
        console.error('Login error:', error);
        document.getElementById('error-message').textContent = 'Invalid username or password';
        document.getElementById('error-alert').style.display = 'block';
    });
}

function logout(event) {
    event.preventDefault();
    const form = event.target;
    
    fetch(form.action, {
        method: 'POST',
        headers: {
            'Authorization': localStorage.getItem('jwt_token')
        }
    }).then(() => {
        localStorage.removeItem('jwt_token');
        document.cookie = 'jwt_token=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;';
        window.location.href = '/';
    });
}

// Add token to all fetch requests
function addAuthHeader(config) {
    const token = localStorage.getItem('jwt_token');
    if (token && !config.headers.has('Authorization')) {
        config.headers.set('Authorization', token);
    }
    return config;
}

// Override fetch to include credentials and auth header
const originalFetch = window.fetch;
window.fetch = function(url, config = {}) {
    config.credentials = 'include';
    config.headers = new Headers(config.headers || {});
    config = addAuthHeader(config);
    return originalFetch(url, config);
};

// Initialize auth state
document.addEventListener('DOMContentLoaded', function() {
    const token = localStorage.getItem('jwt_token');
    if (token) {
        // Verify token is still valid
        fetch('/api/auth/verify', {
            method: 'GET',
            headers: {
                'Authorization': token
            }
        }).catch(() => {
            // If token is invalid, clear it
            localStorage.removeItem('jwt_token');
        });
    }
});

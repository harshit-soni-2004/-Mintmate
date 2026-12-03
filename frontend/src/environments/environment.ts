const isLocalhost =
  typeof window !== 'undefined' &&
  (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1');

export const environment = {
  apiUrl: isLocalhost
    ? 'http://localhost:8080/api/v1'
    : 'https://spendsense-api-pkag.onrender.com/api/v1',
  googleClientId: '643600067186-lfnqh2n2lagtevutnpbc0shfu4mmj0gp.apps.googleusercontent.com',
};


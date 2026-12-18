import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { App } from './app/App';
import { TenantAuthProvider } from './app/TenantAuthProvider';
import './styles.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <TenantAuthProvider>
        <App />
      </TenantAuthProvider>
    </BrowserRouter>
  </StrictMode>,
);

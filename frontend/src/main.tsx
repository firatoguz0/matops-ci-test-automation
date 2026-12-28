import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { App } from './App';
import './renkler.css';
import './genel.css';

const kok = document.getElementById('kok');
if (!kok) throw new Error('index.html içinde "kok" öğesi yok.');

createRoot(kok).render(
  <StrictMode>
    <App />
  </StrictMode>,
);

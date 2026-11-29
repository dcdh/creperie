import ReactDOM from 'react-dom/client';
import * as React from 'react';
import {PrimeReactProvider} from 'primereact/api';
import 'primereact/resources/themes/lara-light-teal/theme.css';
import 'primereact/resources/primereact.min.css';
import 'primeicons/primeicons.css';
import '../style.css';
import PriseDeCommande from './PriseDeCommande.tsx';
import {SSEProvider} from 'react-hooks-sse';
import {CuisineNotifications} from './CuisineNotification.tsx';

const root = ReactDOM.createRoot(
    document.getElementById('root') as HTMLElement
);
root.render(
    <React.StrictMode>
        <PrimeReactProvider>
            <SSEProvider endpoint="/notifier/sse/stream">
                <PriseDeCommande/>
                <CuisineNotifications/>
            </SSEProvider>
        </PrimeReactProvider>
    </React.StrictMode>
);

import {useEffect, useRef} from 'react';
import {useSSE} from 'react-hooks-sse';
import {Toast} from 'primereact/toast';
import type {CommandePretePourEtreServie} from './api/model';

export function CuisineNotifications() {
    const notification = useSSE<CommandePretePourEtreServie | undefined>('CommandePretePourEtreServie', undefined);
    const toast = useRef<Toast>(null);

    useEffect(() => {
        if (notification) {
            toast.current?.show({
                severity: 'success',
                summary: `Table ${notification.numeroDeTable}`,
                detail: 'La commande est prête à être servie.',
                life: 7000,
            });
        }
    }, [notification]);

    return <Toast ref={toast} />;
}

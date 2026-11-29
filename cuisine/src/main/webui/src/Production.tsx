import {useEffect, useRef, useState} from 'react';
import {useSSE} from 'react-hooks-sse';
import {Button} from 'primereact/button';
import {Message} from 'primereact/message';
import {ProgressSpinner} from 'primereact/progressspinner';
import {Tag} from 'primereact/tag';
import {Toast} from 'primereact/toast';
import type {CommandeAProduire, Message as ServiceMessage} from './api/model';
import {getProduction} from './api/endpoints';
import {CommandeCard} from './CommandeCard';

export function Production() {
    const premiereCommande = useSSE<ServiceMessage | undefined>('PremiereCommandeDuService', undefined);
    const commandeAProduire = useSSE<CommandeAProduire | undefined>('CommandeAProduire', undefined);
    const toast = useRef<Toast>(null);
    const [commandes, setCommandes] = useState<CommandeAProduire[]>([]);
    const [chargement, setChargement] = useState<'enCours' | 'charge' | 'erreur'>('enCours');
    const [tentative, setTentative] = useState(0);
    const commandesTerminees = useRef(new Set<string>());

    useEffect(() => {
        let active = true;
        getProduction().then((productions) => {
            if (!active) return;

            const terminees = new Set(commandesTerminees.current);
            setCommandes((precedentes) => {
                const commandesParId = new Map<string, CommandeAProduire>();
                for (const commande of [...productions, ...precedentes]) {
                    if (!terminees.has(commande.id)) commandesParId.set(commande.id, commande);
                }
                return [...commandesParId.values()];
            });
            setChargement('charge');
        }).catch(() => {
            if (active) setChargement('erreur');
        });

        return () => { active = false; };
    }, [tentative]);

    useEffect(() => {
        if (premiereCommande) {
            toast.current?.show({severity: 'info', summary: 'Début du service', detail: premiereCommande.message, life: 6000});
        }
    }, [premiereCommande]);

    useEffect(() => {
        if (commandeAProduire && !commandesTerminees.current.has(commandeAProduire.id)) {
            setCommandes((precedentes) =>
                precedentes.some(({id}) => id === commandeAProduire.id)
                    ? precedentes
                    : [...precedentes, commandeAProduire],
            );
        }
    }, [commandeAProduire]);

    const terminer = (id: string) => {
        commandesTerminees.current.add(id);
        setCommandes((precedentes) => precedentes.filter((commande) => commande.id !== id));
    };

    return (
        <>
            <header className="topbar">
                <div className="topbar-inner">
                    <span className="brand"><i className="pi pi-shop brand-icon" aria-hidden="true" />Crêperie</span>
                    <span className="module-name">Cuisine</span>
                </div>
            </header>
            <main className="workspace" aria-busy={chargement === 'enCours'}>
                <div className="page-heading">
                    <h1>Commandes à préparer</h1>
                    <Tag className="status-label is-pending" value={`${commandes.length} en attente`} />
                </div>

                {chargement === 'erreur' && (
                    <div className="retry">
                        <Message severity="error" text="Impossible de charger les commandes à préparer." />
                        <Button className="action-button" label="Réessayer" outlined icon="pi pi-refresh"
                                onClick={() => {
                                    setChargement('enCours');
                                    setTentative((valeur) => valeur + 1);
                                }} />
                    </div>
                )}
                {chargement === 'enCours' && (
                    <div className="loading-state" role="status">
                        <ProgressSpinner aria-hidden="true" />
                        Chargement des commandes…
                    </div>
                )}
                {chargement === 'charge' && commandes.length === 0 && (
                    <div className="empty-state">
                        <i className="pi pi-check-circle" aria-hidden="true" />
                        Aucune commande à préparer.
                    </div>
                )}
                <div className="production-grid">
                    {commandes.map((commande) => (
                        <CommandeCard key={commande.id} commande={commande} onTerminee={terminer} />
                    ))}
                </div>
            </main>
            <Toast ref={toast} />
        </>
    );
}

import {useEffect, useState} from 'react';
import {useSSE} from 'react-hooks-sse';
import {Button} from 'primereact/button';
import {Card} from 'primereact/card';
import {Column} from 'primereact/column';
import {DataTable} from 'primereact/datatable';
import {Message} from 'primereact/message';
import {ProgressSpinner} from 'primereact/progressspinner';
import {Tag} from 'primereact/tag';
import {getEvents, getStatistiquesCommandes, getStatistiquesFrequentation} from './api/endpoints';
import type {AuditEvent, CommandeStatistique, FrequentationStatistique} from './api/model';

const formatNombre = new Intl.NumberFormat('fr-FR');
const formatService = new Intl.DateTimeFormat('fr-FR', {dateStyle: 'medium', timeZone: 'UTC'});
const formatEvenement = new Intl.DateTimeFormat('fr-FR', {dateStyle: 'short', timeStyle: 'short'});

function dateService(date: string) {
    const instant = new Date(date);
    return Number.isNaN(instant.getTime()) ? date : formatService.format(instant);
}

function dateEvenement(date: string) {
    const instant = new Date(date.replace(/\[.*\]$/, ''));
    return Number.isNaN(instant.getTime()) ? date : formatEvenement.format(instant);
}

export default function DashboardStatistiques() {
    const notification = useSSE<AuditEvent | undefined>('LiveEvents', undefined);
    const [events, setEvents] = useState<AuditEvent[]>([]);
    const [commandes, setCommandes] = useState<CommandeStatistique[]>([]);
    const [frequentations, setFrequentations] = useState<FrequentationStatistique[]>([]);
    const [loading, setLoading] = useState(true);
    const [erreur, setErreur] = useState(false);
    const [tentative, setTentative] = useState(0);

    useEffect(() => {
        let active = true;
        Promise.all([getEvents(), getStatistiquesCommandes(), getStatistiquesFrequentation()])
            .then(([eventsRes, commandesRes, frequentationsRes]) => {
                if (!active) return;
                setEvents(eventsRes ?? []);
                setCommandes(commandesRes ?? []);
                setFrequentations(frequentationsRes ?? []);
                setErreur(false);
            })
            .catch(() => { if (active) setErreur(true); })
            .finally(() => { if (active) setLoading(false); });

        return () => { active = false; };
    }, [notification, tentative]);

    const clients = frequentations.reduce((total, service) => total + service.nombreDeClients, 0);
    const totalCommandes = commandes.reduce((total, service) => total + service.nombreDeCommandes, 0);
    const produites = commandes.reduce((total, service) => total + service.nombreDeCommandeProduite, 0);
    const maxClients = Math.max(1, ...frequentations.map(({nombreDeClients}) => nombreDeClients));

    return (
        <>
            <header className="topbar">
                <div className="topbar-inner">
                    <span className="brand"><i className="pi pi-shop brand-icon" aria-hidden="true" />Crêperie</span>
                    <span className="module-name">Gestion</span>
                </div>
            </header>
            <main className="workspace" aria-busy={loading}>
                <div className="page-heading">
                    <h1>Suivi d’activité</h1>
                    <Button className="action-button" icon="pi pi-refresh" label="Actualiser" outlined
                            loading={loading} onClick={() => {
                                setLoading(true);
                                setTentative((valeur) => valeur + 1);
                            }} />
                </div>
                {erreur && <Message className="feedback" severity="error" text="Impossible d’actualiser les statistiques." />}
                {loading && (
                    <div className="loading-state" role="status">
                        <ProgressSpinner aria-hidden="true" /> Chargement des statistiques…
                    </div>
                )}

                <section className="metrics" aria-label="Totaux des services">
                    {[
                        {label: 'Clients accueillis', valeur: clients, icone: 'pi-users'},
                        {label: 'Commandes enregistrées', valeur: totalCommandes, icone: 'pi-receipt'},
                        {label: 'Commandes produites', valeur: produites, icone: 'pi-check-circle'},
                    ].map(({label, valeur, icone}) => (
                        <Card className="panel metric" key={label}>
                            <i className={`pi ${icone} metric-icon`} aria-hidden="true" />
                            <p className="muted">{label}</p>
                            <strong>{loading || (erreur && !commandes.length && !frequentations.length) ? '—' : formatNombre.format(valeur)}</strong>
                        </Card>
                    ))}
                </section>

                <div className="dashboard-grid">
                    <div className="dashboard-main">
                        <Card className="panel" title={<h2>Fréquentation par service</h2>}>
                            {frequentations.length > 0 ? (
                                <ul className="attendance-list">
                                    {frequentations.map(({dateDeService, nombreDeClients}) => (
                                        <li key={dateDeService}>
                                            <time dateTime={dateDeService}>{dateService(dateDeService)}</time>
                                            <div className="attendance-track" aria-hidden="true">
                                                <span style={{width: `${nombreDeClients / maxClients * 100}%`}} />
                                            </div>
                                            <strong>{formatNombre.format(nombreDeClients)} clients</strong>
                                        </li>
                                    ))}
                                </ul>
                            ) : <p className="empty-state">{loading ? 'Chargement…' : erreur ? 'Données indisponibles.' : 'Aucun service enregistré.'}</p>}
                        </Card>

                        <Card className="panel" title={<h2>Commandes par service</h2>}>
                            <DataTable value={commandes} dataKey="dateDeService" size="small"
                                       paginator={commandes.length > 5} rows={5}
                                       tableStyle={{minWidth: '39rem'}}
                                       emptyMessage={loading ? 'Chargement…' : erreur ? 'Données indisponibles.' : 'Aucune commande enregistrée.'}>
                                <Column field="dateDeService" header="Service" sortable
                                        body={(service: CommandeStatistique) => dateService(service.dateDeService)} />
                                <Column field="nombreDeCommandes" header="Total" />
                                <Column field="nombreDeCommandesEnCoursDePrise" header="En saisie" />
                                <Column field="nombreDeCommandesFinalisees" header="Finalisées" />
                                <Column field="nombreDeCommandesEnProduction" header="En cuisine" />
                                <Column field="nombreDeCommandeProduite" header="Produites" />
                            </DataTable>
                            {commandes.filter(({plats}) => plats.length > 0).map(({dateDeService, plats}) => (
                                <details className="plats-details" key={dateDeService}>
                                    <summary>Plats du {dateService(dateDeService)}</summary>
                                    <ul>
                                        {plats.map(({nom, nombreDePlatsCommandes}) => (
                                            <li key={nom}><span>{nom}</span><strong>{formatNombre.format(nombreDePlatsCommandes)}</strong></li>
                                        ))}
                                    </ul>
                                </details>
                            ))}
                        </Card>
                    </div>

                    <aside aria-label="Journal d’activité">
                        <Card className="panel" title={<h2>Journal d’activité</h2>}>
                            {events.length > 0 ? (
                                <ol className="activity-list">
                                    {events.map((event, index) => (
                                        <li key={`${event.creationDate}-${event.eventType}-${index}`}>
                                            <div className="event-meta">
                                                <Tag value={event.applicationName} className="status-label" />
                                                <time dateTime={event.creationDate}>{dateEvenement(event.creationDate)}</time>
                                            </div>
                                            <h3>{event.eventType}</h3>
                                            <p>{event.message}</p>
                                        </li>
                                    ))}
                                </ol>
                            ) : <p className="empty-state">{loading ? 'Chargement…' : erreur ? 'Données indisponibles.' : 'Aucun événement enregistré.'}</p>}
                        </Card>
                    </aside>
                </div>
            </main>
        </>
    );
}

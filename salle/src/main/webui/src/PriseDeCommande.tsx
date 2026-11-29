import {useState, type FormEvent} from 'react';
import {Button} from 'primereact/button';
import {Card} from 'primereact/card';
import {InputNumber} from 'primereact/inputnumber';
import {Message} from 'primereact/message';
import {Tag} from 'primereact/tag';
import {
    postPriseDeCommandeCommencerLaPriseDeCommande,
    postPriseDeCommandeCommandIdentifierAjouterPlat,
    postPriseDeCommandeCommandIdentifierFinaliserLaCommande,
} from './api/endpoints';
import {Status, type Response} from './api/model';

const tables = Array.from({length: 10}, (_, index) => index + 1);

const menu = [
    {titre: 'Galettes', plats: [
        {nom: 'oeuf emental', libelle: 'Œuf & emmental'},
        {nom: 'oeuf jambon blanc', libelle: 'Œuf & jambon blanc'},
    ]},
    {titre: 'Crêpes', plats: [
        {nom: 'nutella', libelle: 'Nutella'},
        {nom: 'caramel beurre salé', libelle: 'Caramel au beurre salé'},
    ]},
];

const libelles = new Map(menu.flatMap(({plats}) => plats.map(({nom, libelle}) => [nom, libelle])));

export default function PriseDeCommande() {
    const [numeroDeTable, setNumeroDeTable] = useState(1);
    const [nombreDeConvives, setNombreDeConvives] = useState<number | null>(1);
    const [response, setResponse] = useState<Response | null>(null);
    const [enCours, setEnCours] = useState<string | null>(null);
    const [erreur, setErreur] = useState('');

    const commande = response?.commande;
    const ouverte = commande?.status === Status.EN_COURS_DE_PRISE;
    const finalisee = commande?.status === Status.FINALISEE;
    const occupe = enCours !== null;
    const quantites = new Map<string, number>();
    for (const plat of commande?.plats ?? []) {
        quantites.set(plat.nom, (quantites.get(plat.nom) ?? 0) + 1);
    }

    const executer = async (action: string, appel: () => Promise<Response>) => {
        setEnCours(action);
        setErreur('');
        try {
            setResponse(await appel());
        } catch {
            setErreur('Impossible de mettre à jour la commande. Réessayez.');
        } finally {
            setEnCours(null);
        }
    };

    const commencer = (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (nombreDeConvives !== null && nombreDeConvives >= 1 && !ouverte && !occupe) {
            void executer('ouvrir', () => postPriseDeCommandeCommencerLaPriseDeCommande({
                numeroDeTable,
                nombreDeConvives,
            }));
        }
    };

    return (
        <>
            <header className="topbar">
                <div className="topbar-inner">
                    <span className="brand"><i className="pi pi-shop brand-icon" aria-hidden="true" />Crêperie</span>
                    <span className="module-name">Salle</span>
                </div>
            </header>
            <main className="workspace">
                <div className="page-heading"><h1>Prise de commande</h1></div>
                {erreur && <Message className="feedback" severity="error" text={erreur} />}

                <div className="salle-grid">
                    <div className="salle-workflow">
                        <Card className="panel" title={<h2>Choisir une table</h2>}>
                            <form onSubmit={commencer} className="table-form">
                                <fieldset disabled={ouverte || occupe}>
                                    <legend>Numéro de table</legend>
                                    <div className="table-grid">
                                        {tables.map((table) => (
                                            <Button key={table} type="button" label={String(table)}
                                                    aria-label={`Table ${table}`} aria-pressed={table === numeroDeTable}
                                                    className="action-button table-button"
                                                    outlined={table !== numeroDeTable}
                                                    onClick={() => setNumeroDeTable(table)} />
                                        ))}
                                    </div>
                                </fieldset>
                                <div className="guests-control">
                                    <label htmlFor="convives">Nombre de convives</label>
                                    <InputNumber inputId="convives" value={nombreDeConvives} min={1}
                                                 showButtons useGrouping={false} disabled={ouverte || occupe}
                                                 onValueChange={(event) => setNombreDeConvives(event.value ?? null)} />
                                </div>
                                <Button className="action-button" type="submit" icon="pi pi-plus"
                                        label="Ouvrir la commande" loading={enCours === 'ouvrir'}
                                        disabled={ouverte || occupe || nombreDeConvives === null || nombreDeConvives < 1} />
                            </form>
                        </Card>
                        <Card className="panel" title={<h2>Ajouter un plat</h2>}>
                            <div className="menu-grid">
                                {menu.map(({titre, plats}) => (
                                    <section className="menu-group" key={titre}>
                                        <h3>{titre}</h3>
                                        {plats.map(({nom, libelle}) => (
                                            <Button key={nom} type="button" className="action-button menu-item"
                                                    outlined label={libelle} icon="pi pi-plus" iconPos="right"
                                                    disabled={!ouverte || occupe} loading={enCours === nom}
                                                    onClick={() => {
                                                        if (commande) {
                                                            void executer(nom, () => postPriseDeCommandeCommandIdentifierAjouterPlat(
                                                                commande.commandeIdentifier, {nom},
                                                            ));
                                                        }
                                                    }} />
                                        ))}
                                    </section>
                                ))}
                            </div>
                        </Card>
                    </div>

                    <aside aria-label="Récapitulatif">
                        <Card className="panel ticket" title={<h2>{commande ? `Table ${commande.numeroDeTable}` : 'Commande'}</h2>}>
                            {commande ? (
                                <>
                                    <div className="ticket-meta">
                                        <p className="muted">{commande.nombreDeConvives} convive{commande.nombreDeConvives === 1 ? '' : 's'}</p>
                                        <Tag value={finalisee ? 'Envoyée en cuisine' : 'En cours'} className={`status-label ${ouverte ? 'is-pending' : ''}`} />
                                    </div>
                                    {quantites.size > 0 ? (
                                        <ul className="ticket-items">
                                            {[...quantites].map(([nom, quantite]) => (
                                                <li key={nom}><span>{libelles.get(nom) ?? nom}</span><strong>× {quantite}</strong></li>
                                            ))}
                                        </ul>
                                    ) : <p className="empty-state">Aucun plat ajouté.</p>}
                                    {ouverte && (
                                        <Button className="action-button full-width" label="Envoyer en cuisine"
                                                icon="pi pi-send" disabled={occupe} loading={enCours === 'finaliser'}
                                                onClick={() => void executer('finaliser', () =>
                                                    postPriseDeCommandeCommandIdentifierFinaliserLaCommande(commande.commandeIdentifier)
                                                )} />
                                    )}
                                </>
                            ) : (
                                <div className="empty-state">
                                    <i className="pi pi-receipt" aria-hidden="true" />
                                    Ouvrez une commande pour afficher son récapitulatif.
                                </div>
                            )}
                        </Card>
                    </aside>
                </div>
            </main>
        </>
    );
}

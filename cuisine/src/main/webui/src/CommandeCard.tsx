import {useState} from 'react';
import {Button} from 'primereact/button';
import {Card} from 'primereact/card';
import {Message} from 'primereact/message';
import type {CommandeAProduire} from './api/model';
import {postProductionMarkProductionTerminee} from './api/endpoints';

interface Props {
    commande: CommandeAProduire;
    onTerminee: (id: string) => void;
}

export function CommandeCard({commande, onTerminee}: Props) {
    const [enCours, setEnCours] = useState(false);
    const [erreur, setErreur] = useState(false);
    const quantites = new Map<string, number>();
    for (const plat of commande.plats) {
        quantites.set(plat.nom, (quantites.get(plat.nom) ?? 0) + 1);
    }

    const terminer = async () => {
        setEnCours(true);
        setErreur(false);
        try {
            await postProductionMarkProductionTerminee({id: commande.id});
            onTerminee(commande.id);
        } catch {
            setErreur(true);
        } finally {
            setEnCours(false);
        }
    };

    return (
        <Card className="panel production-card"
              title={<h2>Commande {commande.id}</h2>}
              subTitle={`${commande.plats.length} plat${commande.plats.length === 1 ? '' : 's'}`}>
            {quantites.size > 0 ? (
                <ul className="plat-list">
                    {[...quantites].map(([nom, quantite]) => (
                        <li key={nom}><strong className="plat-quantity">× {quantite}</strong><span>{nom}</span></li>
                    ))}
                </ul>
            ) : <p className="muted">Aucun plat dans cette commande.</p>}
            <div className="card-action">
                {erreur && <Message className="feedback" severity="error" text="La commande n’a pas pu être terminée." />}
                <Button className="action-button full-width" label="Marquer comme terminée" icon="pi pi-check"
                        loading={enCours} onClick={terminer} />
            </div>
        </Card>
    );
}

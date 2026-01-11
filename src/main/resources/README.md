# Pleenk Marketplace - Test Technique

Mini marketplace avec intégration de Pleenk pour le paiement .

## Architecture

Le projet est divisé en deux parties :

**Backend (Spring Boot 3.x + Java 21)**
- API pour gérer les produits et les paiements
- Génération de liens de paiement Pleenk 
- Gestion des notifications dde paiement sur le webhook via ngrok
- Base de données H2 en mémoire pour faciliter

**Frontend (Next.js )**
- Leger marketplace avec 3 produits
- Redirection vers Pleenk pour le paiement
- Pages de confirmation (succès/échec)

## Version utilisé

- Java 21
- Node.js 22
- Un compte Pleenk sandbox configuré

## Lancement des applications

### Backend
cd pleenk-marketplace-backend

# Créer un fichier .env a la racine et ajouter les variables :
PLEENK_CONFIDENTIALITY_WALLET=votre_wallet_id
PLEENK_PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----"

# Lancer l'application

Le backend démarre sur http://localhost:8080

### Frontend
cd pleenk-marketplace-frontend

# Installer les dépendances
npm install

# Lancer le serveur de développement
npm run dev

Le frontend est accessible sur http://localhost:3000



### Tester les webhooks en local

Pour recevoir les webhooks de Pleenk en local, j'ai exposeé le 8080 avec ngrok :
ngrok http 8080

Puis j'ai configurer l'URL du webhook dans mon compte Pleenk 



## Retours sur la documentation 

**Points positifs :**
- La documentation des webhooks est claire avec des exemples de code
- La structure des événements est bien documentée

**Probleme rencontré :**
- Je n'ai pas pu payer avec une carte bleu sur l'environnement sandBox, ca me mettait tout le temps que le numéro de carte est invalide

## Auteur

Charles Divaret - Test technique Pleenk
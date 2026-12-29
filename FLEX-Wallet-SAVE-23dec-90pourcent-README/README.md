# FLEX-Wallet

Application web de portefeuille electronique multi-devises, developpee en Java Spring Boot.
Projet INF151 - Universite de Yaounde I.

## Fonctionnalites

- Inscription et connexion utilisateur
- Gel et degel de compte (freeze / unfreeze)
- Creation de wallet et consultation du solde
- Support multi-devises : XAF, EUR, USD, NGN
- Taux de change et conversion de devises
- Depot et retrait avec verification du solde
- Transfert entre utilisateurs avec frais et taxe
- FR-08 : Paiement marchand avec commission de 1%
- Historique des transactions
- FR-10 : Rapports quotidiens et mensuels

## Technologies

- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- Base de donnees relationnelle
- HTML / CSS / JavaScript
- Maven

## Endpoints API

- POST /api/auth/register : Inscription
- POST /api/auth/login : Connexion
- POST /api/auth/{id}/freeze : Geler un compte
- POST /api/auth/{id}/unfreeze : Degeler un compte
- GET /api/wallets/{userId} : Wallets utilisateur
- POST /api/wallets : Creer un wallet
- GET /api/wallets/{userId}/balance : Solde
- GET /api/exchange-rates : Liste des taux
- POST /api/exchange-rates : Ajouter un taux
- GET /api/exchange-rates/convert : Convertir
- GET /api/transactions/{userId} : Historique
- POST /api/transactions/transfer : Transfert
- POST /api/transactions/merchant-payment : Paiement marchand FR-08
- POST /api/transactions/deposit : Depot
- POST /api/transactions/withdraw : Retrait
- GET /api/reports/daily : Rapport quotidien FR-10
- GET /api/reports/monthly : Rapport mensuel FR-10

## Lancer l'application

    cd FLEX-Wallet-SAVE-23dec-90pourcent-README
    mvn spring-boot:run

Puis ouvrir http://localhost:8080

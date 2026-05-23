# devoir_Java

## Partie 1 : Audit Architectural et Analyse Critique

### 1. Héritage et Liskov

DemandeCredit ne doit pas hériter de CompteClient, car une demande de crédit n’est pas un compte client. Elle doit plutôt être associée à un compte ou à un client.

Cette mauvaise relation viole le principe de substitution de Liskov, car une DemandeCredit ne peut pas remplacer correctement un CompteClient dans le système.

Par exemple :

```java
CompteClient compte = new DemandeCredit();  accepté en Java, mais faux métier
```

### 2. Fuite d'Abstraction

La méthode getDocumentsGarantie() retourne directement la liste interne de l’objet. Cela casse l’encapsulation, car un autre développeur peut modifier cette liste sans passer par les règles métier de DemandeCredit.

Par exemple :

```java
demande.getDocumentsGarantie().clear();
demande.getDocumentsGarantie().add(null);
```

Ces instructions modifient les documents directement, sans contrôle ni validation. Il faudrait plutôt retourner une copie de la liste ou une liste non modifiable, et ajouter des méthodes métier comme ajouterDocumentGarantie().

### 3.a. Utilisation de double pour les montants

Utiliser double pour un montant bancaire est risqué, car ce type peut provoquer des erreurs de précision dans les calculs. Dans une application de crédit, cela peut fausser les frais ou le montant total.

Exemple :

```java
double total = 0.1 + 0.2;   donne parfois 0.30000000000000004
```

Il faut plutôt utiliser BigDecimal, qui est plus adapté aux calculs financiers.

### 3.b. Utilisation de String pour le statut

Utiliser une String pour le statut est dangereux, car on peut écrire une valeur invalide ou changer l’état dans n’importe quel ordre. Cela rend les transitions difficiles à contrôler.

Exemple :

```java
demande.setStatut("ACCEPTER");  valeur invalide
demande.setStatut("VALIDE");    sans passer par EN_ANALYSE
```

L’approche DDD correcte est d’utiliser une énumération comme StatutDemande et des méthodes métier pour contrôler les transitions, par exemple valider() ou rejeter().

### 4. Modèle Anémique vs Modèle Riche

Le service AnalyseCreditService contient trop de logique métier. Dans un modèle riche, les règles doivent être placées dans les objets du domaine.

Par exemple, la demande peut vérifier elle-même ses garanties :

```java
demande.aAssezDeGaranties();
demande.calculerMontantTotal();
demande.valider();
```

Les vérifications des documents et les transitions de statut doivent être dans DemandeCredit. Le calcul des frais doit être placé dans un objet métier comme Montant ou FraisDossier. Le service doit seulement orchestrer le traitement.



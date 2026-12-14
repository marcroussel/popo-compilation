# Rapport de Projet : Compilation

## Sommaire
- [Introduction](#introduction)
- [I. Organisation générale du projet](#i-organisation-générale-du-projet)
- [II. Foinctionnalité 1 : Les expressions mathématiques](#ii-foinctionnalité-1--les-expressions-mathématiques)
- [III. Foinctionnalité 2 : Les variables](#iii-foinctionnalité-2--les-variables)
- [IV. Foinctionnalité 3 : Les conditionnelles](#iv-foinctionnalité-3--les-conditionnelles)
- [V. Foinctionnalité 4 : Les boucles](#v-foinctionnalité-4--les-boucles)
- [VI. Foinctionnalité 5 : Les fonctions](#vi-foinctionnalité-5--les-fonctions)

## Introduction

## I. Organisation générale du projet

## II. Foinctionnalité 1 : Les expressions mathématiques
### 1. Etat d'avancement
Tout types d'expressions mathématiques avec les symboles suivants sont supportés par le compilateur :
- Opération arithmétique : `+`, `-`, `*`, `/` , `%`.
- Opération logique : `&&`, `||`, `!`.
- Comparaison : `==`, `!=`, `<`, `>`, `<=`, `>=`.
- Priorité des opérations : les parenthèses `(` et `)` sont supportées pour gérer la priorité des opérations.
- Espaces blancs : les espaces blancs sont ignorés par le compilateur.

### 2. Difficultés rencontrés
Au niveau de la génération des tokens, le plus difficile était de différencier les opérateurs arithmétiques et logiques. En effet, certains symboles sont utilisés pour les deux types d'opérations, comme le symbole `!` qui peut être utilisé pour l'opération logique `!=` ou pour l'opération binaire `!` ("not") ou alors l'opération de soustraction `2-1` qu'il faut différencier du moins unaire `-1`. Il a fallu mettre en place une logique pour différencier ces deux cas.

### 3. Détails des problèmes
Auccuns problèmes détectés pour cette fonctionnalité.


## III. Foinctionnalité 2 : Les variables
### 1. Etat d'avancement
### 2. Difficultés rencontrés
### 3. Détails des problèmes


## IV. Foinctionnalité 3 : Les conditionnelles 
### 1. Etat d'avancement
### 2. Difficultés rencontrés
### 3. Détails des problèmes


## V. Foinctionnalité 4 : Les boucles
### 1. Etat d'avancement
### 2. Difficultés rencontrés
### 3. Détails des problèmes


## VI. Foinctionnalité 5 : Les fonctions
### 1. Etat d'avancement
### 2. Difficultés rencontrés
### 3. Détails des problèmes


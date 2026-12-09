# 🛡️ AllSafe - Sécurisation & Cryptographie Post-Quantique (PQC)

## Présentation du Projet
Ce projet est une version sécurisée de l'application Android intentionnellement vulnérable **AllSafe** (développée par t0thkr1s). L'objectif de cette refonte est de démontrer l'application des standards **OWASP MASVS** (Mobile Application Security Verification Standard) et d'anticiper les menaces futures en intégrant des concepts de **Cryptographie Post-Quantique (PQC)**.

Ce projet a été réalisé dans le cadre du cours *Sécurité IT et Confiance Numérique* .

##  Objectifs de Sécurité
L'analyse statique initiale (réalisée via MobSF et JADX) a révélé plus de 20 vulnérabilités. Cinq failles critiques ont été sélectionnées pour être corrigées, avec une attention particulière portée à la protection des futures clés cryptographiques (ex: Kyber / ML-KEM).

###  Les 5 Failles Corrigées (et leur lien avec la PQC juste , ces 5 , les restes je n ai rien corriger vollainterement) :

1. **Cryptographie Faible (MASVS-CRYPTO-1 & 2)**
   * *Faille initiale :* Utilisation de MD5, du mode AES/ECB et de clés codées en dur.
   * *Correction :* Remplacement par SHA-256, AES-GCM (avec IV aléatoire) et SecureRandom. 
   * *Lien PQC :* L'AES-GCM assure la robustesse symétrique, tandis que les clés seraient échangées via un algorithme résistant au quantique (ML-KEM).

2. **Fuite de données via les Logs (MASVS-STORAGE-3)**
   * *Faille initiale :* Les données sensibles (mots de passe, clés) étaient affichées en clair dans les logs (Logcat).
   * *Correction :* Suppression de l'affichage des données sensibles et conditionnement des logs à l'environnement de développement (`BuildConfig.DEBUG`).

3. **Base de données Firebase ouverte (MASVS-NETWORK-2)**
   * *Faille initiale :* La base de données Firebase était accessible sans authentification.
   * *Correction :* Ajout d'une couche de chiffrement côté client. Même si la base fuit, les données sont illisibles.

4. **Débogage et Sauvegarde autorisés (MASVS-RESILIENCE-2 & STORAGE-2)**
   * *Faille initiale :* `android:debuggable="true"` et `android:allowBackup="true"` permettaient d'extraire les données (dont d'éventuelles clés privées PQC) via ADB.
   * *Correction :* Passage à `false` dans le `AndroidManifest.xml`. L'application est désormais protégée contre les extractions via ADB Backup.

5. **Composants exportés non protégés (MASVS-PLATFORM-1)**
   * *Faille initiale :* Activités et services ouverts aux autres applications.
   * *Correction :* Passage de `android:exported="true"` à `false`.

##  Démonstration de l'Attaque et de la Correction (ADB Backup)
Pour prouver l'efficacité des correctifs, une attaque par extraction de sauvegarde a été réalisée.
* **Avant :** La commande `adb backup` permettait d'extraire la base SQLite `notes.db` contenant les identifiants des utilisateurs en clair.
* **Après :** Avec `allowBackup="false"`, l'extraction est bloquée, garantissant la sécurité des données locales et des clés cryptographiques.

## Installation et Test
1. Cloner ce dépôt.
2. Ouvrir le projet dans Android Studio.
3. Compiler et lancer sur un émulateur (API 23+).
4. Explorer les modules corrigés dans le dossier `challenges/`.

##  Références
* OWASP MASVS (Mobile Application Security Verification Standard)
* NIST Post-Quantum Cryptography (ML-KEM / Kyber)
* Android Security Best Practices

---
*Projet réalisé par abdos

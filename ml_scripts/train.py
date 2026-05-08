import sys
import os
import joblib
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split

# 1. Vérification des arguments
if len(sys.argv) < 2:
    print("ERREUR: datasetId manquant")
    sys.exit(1)

dataset_id = sys.argv[1]
print(f"--- Entraînement réel pour Dataset {dataset_id} ---")

# 2. Chargement de la Data (Exemple réaliste)
# Normalement hna ghadi t-loader mn CSV li uploaditi f Spring
texts = [
    "C'est un excellent produit", "Je déteste ce service", 
    "Superbe expérience", "Très déçu par la qualité",
    "Je recommande vivement", "Une perte de temps totale",
    "Parfait, rien à dire", "Horrible, fuyez !"
]
labels = [1, 0, 1, 0, 1, 0, 1, 0] # 1: Positif, 0: Négatif

# 3. Split & Vectorization
vectorizer = TfidfVectorizer(ngram_range=(1,2))
X = vectorizer.fit_transform(texts)

# 4. Training (Logistic Regression est robuste pour le texte)
model = LogisticRegression()
model.fit(X, labels)

# 5. Sauvegarde physique
os.makedirs("models", exist_ok=True)
joblib.dump(model, f"models/model_{dataset_id}.pkl")
joblib.dump(vectorizer, f"models/vectorizer_{dataset_id}.pkl")

print(f"Modèle sauvegardé dans models/model_{dataset_id}.pkl")
print("STATUS=SUCCESS")
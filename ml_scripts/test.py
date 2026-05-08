import sys
import joblib
import os
from sklearn.metrics import accuracy_score, f1_score, precision_score, recall_score

if len(sys.argv) < 2:
    print("ERREUR: datasetId manquant")
    sys.exit(1)

dataset_id = sys.argv[1]
model_path = f"models/model_{dataset_id}.pkl"
vec_path = f"models/vectorizer_{dataset_id}.pkl"

if not os.path.exists(model_path):
    print(f"ERREUR: Modèle {dataset_id} introuvable.")
    sys.exit(1)

# 1. Charger les outils
model = joblib.load(model_path)
vectorizer = joblib.load(vec_path)

# 2. Données de Test (Invisibles au modèle)
X_test_raw = [
    "C'est vraiment top", 
    "Mauvaise qualité", 
    "Je n'aime pas du tout", 
    "Bravo pour ce travail"
]
y_true = [1, 0, 0, 1]

# 3. Inférence (Prediction)
X_test_vec = vectorizer.transform(X_test_raw)
y_pred = model.predict(X_test_vec)

# 4. Calcul des métriques réelles avec Sklearn
acc = accuracy_score(y_true, y_pred)
f1 = f1_score(y_true, y_pred, average='weighted')
prec = precision_score(y_true, y_pred, average='weighted')
rec = recall_score(y_true, y_pred, average='weighted')

# 5. Output pour Java (Spring Boot va parser ces lignes)
print(f"ACCURACY={acc}")
print(f"F1_SCORE={f1}")
print(f"PRECISION={prec}")
print(f"RECALL={rec}")
print(f"--- Test réel terminé pour Dataset {dataset_id} ---")
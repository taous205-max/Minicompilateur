


let age = 16;
let message;


if (age >= 18) {
    message = "Majeur";
} else {
    message = "Mineur";
}


let categorie;
if (age < 13) {
    categorie = "Enfant";
} else if (age < 20) {
    categorie = "Adolescent";
} else {
    categorie = "Adulte";
}


let note = 85;
let appreciation;

switch (true) {
    case (note >= 90):
        appreciation = "Excellent";
        break;
    case (note >= 75):
        appreciation = "Bien";
        break;
    case (note >= 50):
        appreciation = "Passable";
        break;
    default:
        appreciation = "Insuffisant";
}


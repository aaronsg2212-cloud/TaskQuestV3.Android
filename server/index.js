const express = require('express');
const mongoose = require('mongoose');

const app = express();
app.use(express.json());

// Connexió a MongoDB
mongoose.connect('mongodb://root:EwnizEv5@localhost:27017/rpgDB?authSource=admin')
  .then(() => console.log('Connectat a MongoDB'))
  .catch(err => console.error('Error de connexió:', err));

// ── Esquemes ──────────────────────────────────────────────

const TascaSchema = new mongoose.Schema({
  id:                  { type: String, required: true },
  titol:               { type: String, required: true },
  dificultat:          { type: Number, required: true },
  estadisticaAfectada: { type: String, required: true },
  completada:          { type: Boolean, default: false },
  tipus:               { type: String, required: true }, // MissioNormal | MissioDiaria | MissioEspecial
  // camps exclusius de MissioDiaria
  repeticions:         { type: Number, default: 0 },
  ultimaCompletacio:   { type: String, default: null },
  // camps exclusius de MissioEspecial
  recompensaXP:        { type: Number, default: 0 }
}, { _id: false });

const EstadisticaSchema = new mongoose.Schema({
  nom:   { type: String, required: true },
  valor: { type: Number, default: 0 }
}, { _id: false });

const UsuariSchema = new mongoose.Schema({
  id:            { type: String, required: true, unique: true },
  nom:           { type: String, required: true },
  nivell:        { type: Number, default: 1 },
  xp:            { type: Number, default: 0 },
  tasques:       { type: [TascaSchema], default: [] },
  estadistiques: { type: [EstadisticaSchema], default: [
    { nom: 'força',        valor: 0 },
    { nom: 'intel·ligencia', valor: 0 },
    { nom: 'creativitat',  valor: 0 },
    { nom: 'disciplina',   valor: 0 },
    { nom: 'salut',        valor: 0 }
  ]}
});

const Usuari = mongoose.model('Usuari', UsuariSchema);

// Endpoints

// GET /usuaris — retorna tots els usuaris
app.get('/usuaris', async (req, res) => {
  try {
    const usuaris = await Usuari.find({}, { __v: 0, _id: 0 });
    res.json(usuaris);
  } catch (err) {
    res.status(500).json({ error: 'Error al obtenir usuaris' });
  }
});

// POST /usuaris — crea un nou usuari
app.post('/usuaris', async (req, res) => {
  try {
    const usuari = new Usuari(req.body);
    await usuari.save();
    res.status(201).json({ missatge: 'Usuari creat correctament' });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// PUT /usuaris/:id — actualitza un usuari existent
app.put('/usuaris/:id', async (req, res) => {
  try {
    const resultat = await Usuari.findOneAndUpdate(
      { id: req.params.id },
      req.body,
      { new: true }
    );
    if (!resultat) return res.status(404).json({ error: 'Usuari no trobat' });
    res.json({ missatge: 'Usuari actualitzat correctament' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// DELETE /usuaris/:id — elimina un usuari
app.delete('/usuaris/:id', async (req, res) => {
  try {
    const resultat = await Usuari.findOneAndDelete({ id: req.params.id });
    if (!resultat) return res.status(404).json({ error: 'Usuari no trobat' });
    res.json({ missatge: 'Usuari eliminat correctament' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.listen(3000, () => console.log('Servidor actiu al port 3000'));
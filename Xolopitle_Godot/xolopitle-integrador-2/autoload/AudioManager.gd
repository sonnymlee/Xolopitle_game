extends Node

# Diccionario de músicas con las rutas exactas de tu proyecto
var musicas: Dictionary = {
	"menu": preload("res://assets/Audio/Music/MusMenu.wav"),
	"partida": preload("res://assets/Audio/Music/MusPartida.wav"),
	#"derrota": preload("res://assets/Audio/Music/MusDerrota.wav"),
	"victoria": preload("res://assets/Audio/Music/MusVictoria.wav"),
}

# Volumen base en dB por pista para mantener una mezcla equilibrada con los SFX
var volumenes_musica: Dictionary = {
	"menu": -18.0,
	"partida": -24.0,
	"derrota": -19.5,
	"victoria": -17.0,
}

# Aquí podrás ir agregando todos los efectos futuros (NPCs, objetos, UI, etc.)
var efectos: Dictionary = {
	# Ejemplo para cuando los tengas:
	# "recoger_item": preload("res://assets/Audio/SFX/RecogerItem.wav"),
	# "hablar_npc": preload("res://assets/Audio/SFX/HablarNPC.wav"),
}

var reproductor_musica: AudioStreamPlayer
var musica_actual: String = ""

func _ready() -> void:
	# Creamos el reproductor de música por código
	reproductor_musica = AudioStreamPlayer.new()
	reproductor_musica.bus = "Musica"
	add_child(reproductor_musica)

func reproducir_musica(nombre: String) -> void:
	if not musicas.has(nombre):
		push_warning("AudioManager: No existe la música '" + nombre + "'")
		return
	
	# Si ya está sonando esa misma canción, no la reinicia
	if musica_actual == nombre and reproductor_musica.playing:
		return
		
	musica_actual = nombre
	reproductor_musica.stream = musicas[nombre]
	reproductor_musica.volume_db = volumenes_musica.get(nombre, -15.0)
	reproductor_musica.play()

func detener_musica() -> void:
	reproductor_musica.stop()
	musica_actual = ""

# Función lista para reproducir cualquier sonido puntual (objetos, NPCs, botones)
func reproducir_sfx(nombre: String) -> void:
	if not efectos.has(nombre):
		push_warning("AudioManager: No existe el efecto '" + nombre + "'")
		return
	
	# Crea un reproductor temporal para que puedan sonar varios efectos a la vez
	var sfx = AudioStreamPlayer.new()
	sfx.stream = efectos[nombre]
	sfx.bus = "SFX"
	add_child(sfx)
	sfx.play()
	# Se elimina solo al terminar de sonar
	sfx.finished.connect(sfx.queue_free)

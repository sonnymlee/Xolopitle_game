extends Node

signal pantalla_completa_cambiada(activa: bool)

var puntaje_actual: int = 0
var lista_puntajes: Array = []
var ruta_archivo: String = "user://puntajes.json"
var _aspecto_original: Window.ContentScaleAspect

func _ready() -> void:
	# ¡MUY IMPORTANTE! Cargar los puntajes ni bien arranca el juego
	cargar_puntajes()
	_aspecto_original = get_window().content_scale_aspect

func _unhandled_input(event: InputEvent) -> void:
	# Easter egg oculto: F11 alterna pantalla completa en cualquier momento
	if event is InputEventKey and event.pressed and not event.echo and event.keycode == KEY_F11:
		alternar_pantalla_completa()
		get_viewport().set_input_as_handled()

func es_pantalla_completa() -> bool:
	var modo := get_window().mode
	return modo == Window.MODE_FULLSCREEN or modo == Window.MODE_EXCLUSIVE_FULLSCREEN

func alternar_pantalla_completa() -> void:
	activar_pantalla_completa(not es_pantalla_completa())

func activar_pantalla_completa(activar: bool) -> void:
	var ventana := get_window()
	if activar:
		# Mantiene la relación de aspecto pixel art 256x240 centrada y nítida
		ventana.content_scale_aspect = Window.CONTENT_SCALE_ASPECT_KEEP
		ventana.mode = Window.MODE_FULLSCREEN
	else:
		ventana.mode = Window.MODE_WINDOWED
		ventana.content_scale_aspect = _aspecto_original
	pantalla_completa_cambiada.emit(activar)

func guardar_puntaje(nombre: String, puntos: int) -> void:
	print("--- INTENTANDO GUARDAR PUNTAJE ---")
	print("Nombre: ", nombre, " | Puntos: ", puntos)
	
	cargar_puntajes() # Traemos los que ya existen
	
	lista_puntajes.append({"nombre": nombre, "puntos": puntos})
	lista_puntajes.sort_custom(func(a, b): return a["puntos"] > b["puntos"])
	
	if lista_puntajes.size() > 5:
		lista_puntajes.resize(5)
		
	var archivo = FileAccess.open(ruta_archivo, FileAccess.WRITE)
	if archivo:
		archivo.store_string(JSON.stringify(lista_puntajes))
		archivo.close()
		print("¡Puntaje guardado con éxito!")
	else:
		print("ERROR: No se pudo abrir el archivo para guardar.")

func cargar_puntajes() -> void:
	lista_puntajes.clear()
	if FileAccess.file_exists(ruta_archivo):
		var archivo = FileAccess.open(ruta_archivo, FileAccess.READ)
		if archivo:
			var data = JSON.parse_string(archivo.get_as_text())
			if data is Array:
				lista_puntajes = data
				print("Puntajes cargados en memoria: ", lista_puntajes.size())
			archivo.close()
	else:
		print("No hay archivo de puntajes todavía (es normal la primera vez).")

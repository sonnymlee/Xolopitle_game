extends Node

var puntaje_actual: int = 0
var lista_puntajes: Array = []
var ruta_archivo: String = "user://puntajes.json"

func _ready() -> void:
	# ¡MUY IMPORTANTE! Cargar los puntajes ni bien arranca el juego
	cargar_puntajes()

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

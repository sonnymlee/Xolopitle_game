extends Control # O extends Control, asegúrate de que coincida con el tipo de tu nodo raíz

# Ajustamos las rutas a como están en TU escena:
@onready var puntaje_label: Label = $Puntaje
@onready var nombre_input: LineEdit = $NombreInput
@onready var btn_reintentar: Button = $ReintentarBtn
@onready var btn_salir: Button = $SalirBtn

func _ready() -> void:
	AudioManager.reproducir_musica("derrota")
	# Mostramos el puntaje guardado
	puntaje_label.text =str(Global.puntaje_actual)

func _on_reintentar_btn_pressed() -> void:
	var nombre_jugador = nombre_input.text
	if nombre_jugador == "":
		nombre_jugador = "AAA" # Nombre por defecto si no escribe nada
		
	# ¡AQUÍ GUARDAMOS EL PUNTAJE!
	Global.guardar_puntaje(nombre_jugador, Global.puntaje_actual)
	
	# Reiniciamos el puntaje para la próxima partida
	Global.puntaje_actual = 0
	
	# Volvemos al juego
	get_tree().change_scene_to_file("res://scenes/test.tscn") # Pon tu ruta correcta aquí


func _on_salir_btn_pressed() -> void:
	get_tree().quit()

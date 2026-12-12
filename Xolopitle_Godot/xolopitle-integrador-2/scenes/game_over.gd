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
		nombre_jugador = "AAA"
		
	# Imprimimos el puntaje antes de guardar para verificar que no sea 0
	print("Puntaje que se va a guardar: ", Global.puntaje_actual)
	
	Global.guardar_puntaje(nombre_jugador, Global.puntaje_actual)
	
	Global.puntaje_actual = 0
	get_tree().change_scene_to_file("res://scenes/MenuInicio.tscn")

func _on_btn_salir_pressed() -> void:
	# En lugar de get_tree().quit(), cambiamos a la escena del menú
	print("¡Hice clic en Salir!") # <--- AÑADE ESTO
	get_tree().change_scene_to_file("res://scenes/MenuInicio.tscn")

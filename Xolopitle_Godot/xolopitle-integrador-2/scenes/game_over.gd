extends Control

# Ajusta estas rutas ($VBoxContainer/...) dependiendo de cómo hayas nombrado tus nodos
@onready var puntaje_label: Label = $VBoxContainer/PuntajeLabel
@onready var nombre_input: LineEdit = $VBoxContainer/NombreInput
@onready var btn_reintentar: Button = $VBoxContainer/ReintentarBtn
@onready var btn_salir: Button = $VBoxContainer/SalirBtn

func _ready() -> void:
	# Mostramos el puntaje guardado en el Autoload
	puntaje_label.text = "Puntaje Final: " + str(Global.puntaje_actual)

# Recuerda conectar la señal "pressed" de tu botón Reintentar a esta función
func _on_reintentar_btn_pressed() -> void:
	var nombre_jugador = nombre_input.text
	if nombre_jugador == "":
		nombre_jugador = "Anónimo"
	
	print("Guardando puntaje de: ", nombre_jugador)
	# Aquí puedes guardar el nombre y el puntaje en un archivo JSON o base de datos si quieres
	
	# Reiniciamos el puntaje global
	Global.puntaje_actual = 0
	
	# Volvemos a cargar la escena principal del juego
	# ¡CAMBIA ESTA RUTA POR LA RUTA DE TU ESCENA DE JUEGO!
	get_tree().change_scene_to_file("res://scenes/partida.tscn") 

# Recuerda conectar la señal "pressed" de tu botón Salir a esta función
func _on_salir_btn_pressed() -> void:
	get_tree().quit()

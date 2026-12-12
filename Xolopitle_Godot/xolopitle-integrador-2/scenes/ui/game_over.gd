extends Control

@onready var fondo_game_over: Sprite2D = $FondoGameOver
@onready var panel_puntaje: Control = $PanelPuntaje
@onready var label_puntaje: Label = $PanelPuntaje/LabelPuntaje
@onready var input_nombre: LineEdit = $PanelPuntaje/InputNombre

@onready var panel_botones: HBoxContainer = $PanelBotones
@onready var btn_reintentar: Button = $PanelBotones/BtnReintentar
@onready var btn_salir: Button = $PanelBotones/BtnSalir

func _ready() -> void:
	AudioManager.reproducir_musica("derrota")
	label_puntaje.text = str(Global.puntaje_actual)

	btn_reintentar.pressed.connect(_on_reintentar_pressed)
	btn_salir.pressed.connect(_on_salir_pressed)

func _guardar_puntaje_actual() -> void:
	var nombre_jugador := input_nombre.text
	if nombre_jugador == "":
		nombre_jugador = "AAA"

	print("Puntaje que se va a guardar: ", Global.puntaje_actual)

	Global.guardar_puntaje(nombre_jugador, Global.puntaje_actual)
	Global.puntaje_actual = 0

func _on_reintentar_pressed() -> void:
	_guardar_puntaje_actual()
	get_tree().change_scene_to_file("res://scenes/niveles/test.tscn")

func _on_salir_pressed() -> void:
	_guardar_puntaje_actual()
	get_tree().change_scene_to_file("res://scenes/ui/MenuInicio.tscn")

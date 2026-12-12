extends Control

const RUTA_PARTIDA := "res://scenes/niveles/test.tscn"

const LEYENDAS: Array[String] = [
	"Eres uno de muchos hackers en esta ciudad.",
	"Muévete lo más ágil posible con WASD para que los guardias no te atrapen.",
	"Tu objetivo es hackear información de suma importancia con la tecla ESPACIO lo más rápido que puedas.",
	"Buena suerte ahí afuera, hacker >;)",
]

@onready var label_encabezado: Label = $MarcoTerminal/PanelTexto/LabelEncabezado
@onready var label_mensaje: Label = $MarcoTerminal/PanelTexto/LabelMensaje
@onready var label_indicador: Label = $MarcoTerminal/PanelTexto/LabelIndicador
@onready var btn_saltar: Button = $PanelBotones/BtnSaltar
@onready var btn_siguiente: Button = $PanelBotones/BtnSiguiente

var indice_actual: int = 0
var _tween_fade: Tween

func _ready() -> void:
	btn_saltar.pressed.connect(_on_saltar_pressed)
	btn_siguiente.pressed.connect(_on_siguiente_pressed)
	_mostrar_leyenda()

func _unhandled_input(event: InputEvent) -> void:
	if event.is_action_pressed("ui_accept"):
		_avanzar()
		get_viewport().set_input_as_handled()
	elif event is InputEventKey and event.pressed and not event.echo and event.keycode == KEY_SPACE:
		_avanzar()
		get_viewport().set_input_as_handled()
	elif event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT:
		_avanzar()
		get_viewport().set_input_as_handled()

func _mostrar_leyenda() -> void:
	var total := LEYENDAS.size()
	label_encabezado.text = "[ TERMINAL // %d / %d ]" % [indice_actual + 1, total]
	label_mensaje.text = LEYENDAS[indice_actual]

	var es_ultima := indice_actual == total - 1
	btn_siguiente.text = "Jugar" if es_ultima else "Siguiente >"
	label_indicador.text = "ESPACIO / ENTER / CLIC para iniciar" if es_ultima else "ESPACIO / ENTER / CLIC para continuar"

	if _tween_fade and _tween_fade.is_running():
		_tween_fade.kill()
	label_mensaje.modulate.a = 0.0
	_tween_fade = create_tween()
	_tween_fade.tween_property(label_mensaje, "modulate:a", 1.0, 0.25)

func _avanzar() -> void:
	indice_actual += 1
	if indice_actual >= LEYENDAS.size():
		_iniciar_partida()
	else:
		_mostrar_leyenda()

func _iniciar_partida() -> void:
	get_tree().change_scene_to_file(RUTA_PARTIDA)

func _on_siguiente_pressed() -> void:
	_avanzar()

func _on_saltar_pressed() -> void:
	_iniciar_partida()

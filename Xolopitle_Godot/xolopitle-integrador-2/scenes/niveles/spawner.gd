extends Node2D

@export var enemigo_scene: PackedScene
@export var objetivo_scene: PackedScene
@export var radio_spawn: float = 400.0 # Qué tan lejos de ti aparecen las cosas
@export var max_enemigos: int = 5 # Límite para que no se llene de enemigos

@onready var player = get_tree().get_first_node_in_group("player")
var timer_spawn: Timer

func _ready() -> void:
	# Creamos un temporizador por código
	timer_spawn = Timer.new()
	timer_spawn.wait_time = 4.0 # Empieza apareciendo algo cada 4 segundos
	timer_spawn.timeout.connect(_on_timer_spawn_timeout)
	add_child(timer_spawn)
	timer_spawn.start()

func _on_timer_spawn_timeout() -> void:
	# 1. Calcular la dificultad basada en el puntaje
	# Cada 500 puntos, el tiempo entre spawns baja 0.5 segundos (mínimo 1.5 seg)
	var nivel_dificultad = Global.puntaje_actual / 500.0
	timer_spawn.wait_time = max(1.5, 4.0 - (nivel_dificultad * 0.5))
	
	# 2. Decidir qué aparecer (50% enemigo, 50% objetivo)
	if randf() > 0.5:
		_spawnear_objeto(enemigo_scene, "enemigo")
	else:
		_spawnear_objeto(objetivo_scene, "objetivo")

func _spawnear_objeto(escena: PackedScene, tipo: String) -> void:
	if escena == null: return
	
	if tipo == "enemigo":
		var enemigos_actuales = get_tree().get_nodes_in_group("enemigos")
		if enemigos_actuales.size() >= max_enemigos:
			return

	var angulo_aleatorio = randf() * TAU 
	var direccion = Vector2(cos(angulo_aleatorio), sin(angulo_aleatorio))
	var posicion_spawn = player.global_position + (direccion * radio_spawn)
	
	var map = get_world_2d().navigation_map
	var punto_seguro = NavigationServer2D.map_get_closest_point(map, posicion_spawn)
	
	var instancia = escena.instantiate()
	
	# ¡EL CAMBIO IMPORTANTE ESTÁ AQUÍ!
	get_parent().add_child(instancia) # Primero lo añadimos al mundo
	instancia.global_position = punto_seguro # Luego le decimos dónde ir
	
	if tipo == "enemigo" and not instancia.is_in_group("enemigos"):
		instancia.add_to_group("enemigos")

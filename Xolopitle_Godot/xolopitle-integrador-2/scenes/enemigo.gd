extends CharacterBody2D
enum State {
	IDLE,
	CHASE,
	RETURN,
	ATTACK,
	DEAD
}

@export_category("Stats")
@export var speed:int = 40
@export var aggro_range: float = 50
@export_category("Related Scene")
@export var death_scene: PackedScene

var state: State = State.IDLE

@onready var spawn_point: Vector2 = global_position
@onready var animation_tree: AnimationTree = $AnimationTree
@onready var animation_playback: AnimationNodeStateMachinePlayback = $AnimationTree["parameters/playback"]
@onready var player: CharacterBody2D = get_tree().get_first_node_in_group("player")
@onready var nav_agent: NavigationAgent2D = $NavigationAgent2D

func _ready() -> void:
	animation_tree.set_active(true)
	
func _physics_process(_delta: float) -> void:

	if distance_to_player() <= aggro_range:
		state = State.CHASE
		move()
	elif global_position.distance_to(spawn_point) > 32:
		state = State.RETURN
		move()
	elif state != State.IDLE:
		state = State.IDLE
		update_animation()
		
func distance_to_player() -> float:
	if player == null:
		return INF
	return global_position.distance_to(player.global_position)

func move() -> void:
	if state == State.CHASE:
		nav_agent.target_position = player.global_position
	elif state == State.RETURN:
		nav_agent.target_position = spawn_point
	
	var next_path_position: Vector2 = nav_agent.get_next_path_position()
	velocity = global_position.direction_to(next_path_position) * speed
	
	if nav_agent.avoidance_enabled:
		nav_agent.set_velocity(velocity)
	else:
		_on_navigation_agent_2d_velocity_computed(velocity)
	move_and_slide()
	
	if state == State.IDLE or State.CHASE:
		if velocity.x < -0.01:
			$Sprite2D.flip_h = true
		elif velocity.x > 0.01:
			$Sprite2D.flip_h = false
	
	update_animation()
	

func update_animation() -> void:
	match  state:
		State.IDLE:
			animation_playback.travel('idle')
		State.CHASE:
			animation_playback.travel("moverx")
		State.RETURN:
			animation_playback.travel("moverab")
			

func _on_navigation_agent_2d_velocity_computed(safe_velocity: Vector2) -> void:
	nav_agent.velocity = safe_velocity


func _on_hitbox_body_entered(body: Node2D) -> void:
	# 1. Ignorar al propio enemigo y al escenario (TileMapLayer)
	if body == self or body.name == "TileMapLayer":
		return
	
	# 2. Imprimir qué tocó (solo si no es el mapa)
	print("¡Algo tocó el hitbox! Es: ", body.name)
	
	# 3. Comprobar si es el jugador
	if body.is_in_group("player"):
		print("¡Es el jugador! Cambiando de escena...")
		set_physics_process(false)
		if death_scene != null:
			get_tree().change_scene_to_packed(death_scene)
		else:
			print("ERROR: death_scene vacía en el Inspector.")

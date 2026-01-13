package bolognese.control;

/**
 * The Node interface is used to represent Nodes in the goals DAG. Nodes must be
 * either Goals, who suggest other Goals / Actions, or Actions, which are the
 * "Terminal" nodes of the DAG.
 */
public sealed interface Node permits Goal, Action {
}

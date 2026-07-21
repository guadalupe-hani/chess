package edu.austral.dissis.chess.engine.multiplayer;

public final class OnlineMessageTypes {
  public static final String MOVE = "move";
  public static final String ROLE_ASSIGNED = "role-assigned";
  public static final String STATE = "state";
  public static final String MOVE_REJECTED = "move-rejected";
  public static final String PROTOCOL_ERROR = "protocol-error";

  private OnlineMessageTypes() {}
}

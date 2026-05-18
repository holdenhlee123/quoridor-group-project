package View;

public enum TypeSkin {
    PAWN,
    WALL,
    BOARD_PREVIEW,
    BOARD_WITHOUT_PREVIEW,
    BACKGROUND,
    MAIN_MENU;

    public static String getRepoWithType(TypeSkin type){
        String result = "";
        switch (type){
            case PAWN:
                result = "Pawn";
                break;
            case WALL:
                result = "Wall";
                break;
            case BOARD_PREVIEW:
            case BOARD_WITHOUT_PREVIEW:
            case BACKGROUND:
                result = "Board";
                break;
            case MAIN_MENU:
                result = "Background";
                break;
        }

        return result + "/";
    }
}

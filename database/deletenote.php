<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try {
    $c = new mysqli("localhost", "root", "", "scoladaydb");
    $c->set_charset("UTF8");
} catch (Exception $e) {
    $info = array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['id'])) {
    $id = (int) $_POST['id'];
    $sql = "DELETE FROM notes WHERE id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $id);
    $stmt->execute();

    $info = array(
        "result" => "SUCCESS",
        "message" => "Note deleted successfully"
    );
    echo json_encode($info);
} else {
    $info = array(
        "result" => "ERROR",
        "message" => "id is required"
    );
    echo json_encode($info);
}
?>
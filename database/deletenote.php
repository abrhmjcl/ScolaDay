<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

$c = new mysqli("localhost", "root", "", "scoladaydb");
if ($c->connect_errno) {
    $info = array(
        "result" => "ERROR",
        "message" => $c->connect_error
    );
    echo json_encode($info);
    die();
}
$c->set_charset("UTF8");

if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['id'])) {
    $id = (int) $_POST['id'];
    $sql = "DELETE FROM notes WHERE id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $id);

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Note deleted successfully"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }

    $stmt->close();
} else {
    echo json_encode(array("result" => "ERROR", "message" => "id and POST method are required"));
}

$c->close();
?>
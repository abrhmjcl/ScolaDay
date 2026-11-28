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

$sql = "SELECT id, type, title, note, subject, category, due_date, is_marked, is_done, image_url FROM notes ORDER BY is_done ASC, id DESC";
$stmt = $c->prepare($sql);
$stmt->execute();
$result = $stmt->get_result();
$array = array();

if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $array[] = $row;
    }
    echo json_encode(array('result' => 'SUCCESS', 'data' => $array));
} else {
    echo json_encode(array('result' => 'SUCCESS', 'data' => array()));
}

$stmt->close();
$c->close();
?>
